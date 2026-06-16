package br.pucpr.taskflow.task.application.features.gettask;

import br.pucpr.taskflow.task.domain.exception.TaskNotFound;
import br.pucpr.taskflow.task.domain.model.Task;
import br.pucpr.taskflow.task.domain.port.TaskRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;

/**
 * Busca uma tarefa pelo identificador.
 */
@ApplicationScoped
public class GetTaskHandler {

    private final TaskRepository taskRepository;

    @Inject
    public GetTaskHandler(TaskRepository taskRepository) {
        this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository must not be null");
    }

    public Task handle(GetTaskQuery query) {
        Objects.requireNonNull(query, "query must not be null");

        return taskRepository.findById(query.id())
                .orElseThrow(() -> new TaskNotFound(query.id()));
    }
}