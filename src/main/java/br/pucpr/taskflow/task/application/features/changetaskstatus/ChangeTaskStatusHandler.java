package br.pucpr.taskflow.task.application.features.changetaskstatus;

import br.pucpr.taskflow.task.domain.exception.TaskNotFound;
import br.pucpr.taskflow.task.domain.model.Task;
import br.pucpr.taskflow.task.domain.port.TaskRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;

/**
 * Altera o status de uma tarefa.
 *
 * <p>A regra de transição fica no próprio agregado. Este handler apenas carrega a tarefa,
 * delega a mudança de status ao domínio e persiste o resultado.</p>
 */
@ApplicationScoped
public class ChangeTaskStatusHandler {

    private final TaskRepository taskRepository;

    @Inject
    public ChangeTaskStatusHandler(TaskRepository taskRepository) {
        this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository must not be null");
    }

    public Task handle(ChangeTaskStatusCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        Task task = taskRepository.findById(command.id())
                .orElseThrow(() -> new TaskNotFound(command.id()));

        task.changeStatus(command.status());

        return taskRepository.save(task);
    }
}