package br.pucpr.taskflow.task.application.features.listtasks;

import br.pucpr.taskflow.task.domain.model.Task;
import br.pucpr.taskflow.task.domain.port.TaskRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Objects;

/**
 * Lista tarefas com filtros opcionais e paginação.
 */
@ApplicationScoped
public class ListTasksHandler {

    private final TaskRepository taskRepository;

    @Inject
    public ListTasksHandler(TaskRepository taskRepository) {
        this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository must not be null");
    }

    public List<Task> handle(ListTasksQuery query) {
        Objects.requireNonNull(query, "query must not be null");

        return taskRepository.search(
                query.projectId(),
                query.status(),
                query.assigneeId(),
                query.pageRequest()
        );
    }
}