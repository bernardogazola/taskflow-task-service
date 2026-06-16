package br.pucpr.taskflow.task.application.features.updatetask;

import br.pucpr.taskflow.task.domain.exception.TaskNotFound;
import br.pucpr.taskflow.task.domain.model.Task;
import br.pucpr.taskflow.task.domain.port.TaskRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;

/**
 * Atualiza parcialmente os dados de conteúdo de uma tarefa.
 *
 * <p>Status e responsável possuem casos de uso próprios para manter suas regras separadas.</p>
 */
@ApplicationScoped
public class UpdateTaskHandler {

    private final TaskRepository taskRepository;

    @Inject
    public UpdateTaskHandler(TaskRepository taskRepository) {
        this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository must not be null");
    }

    public Task handle(UpdateTaskCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        Task task = taskRepository.findById(command.id())
                .orElseThrow(() -> new TaskNotFound(command.id()));

        task.update(command.title(), command.description(), command.priority(), command.dueDate());

        return taskRepository.save(task);
    }
}