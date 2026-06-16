package br.pucpr.taskflow.task.application.features.deletetask;

import br.pucpr.taskflow.task.domain.exception.TaskNotFound;
import br.pucpr.taskflow.task.domain.port.TaskRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;

/**
 * Remove uma tarefa.
 */
@ApplicationScoped
public class DeleteTaskHandler {

    private final TaskRepository taskRepository;

    @Inject
    public DeleteTaskHandler(TaskRepository taskRepository) {
        this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository must not be null");
    }

    public void handle(DeleteTaskCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        if (!taskRepository.deleteById(command.id())) {
            throw new TaskNotFound(command.id());
        }
    }
}