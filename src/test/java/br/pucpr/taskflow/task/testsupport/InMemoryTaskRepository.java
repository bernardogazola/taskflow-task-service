package br.pucpr.taskflow.task.testsupport;

import br.pucpr.taskflow.task.domain.model.Task;
import br.pucpr.taskflow.task.domain.model.TaskStatus;
import br.pucpr.taskflow.task.domain.pagination.PageRequest;
import br.pucpr.taskflow.task.domain.port.TaskRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementação em memória da porta {@link TaskRepository} para testes de unidade.
 */
public class InMemoryTaskRepository implements TaskRepository {

    private final Map<String, Task> store = new ConcurrentHashMap<>();

    @Override
    public Task save(Task task) {
        Objects.requireNonNull(task, "task must not be null");

        store.put(task.getId(), task);
        return task;
    }

    @Override
    public Optional<Task> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Task> search(String projectId,
                             TaskStatus status,
                             UUID assigneeId,
                             PageRequest pageRequest) {
        Objects.requireNonNull(pageRequest, "pageRequest must not be null");

        return store.values()
                .stream()
                .filter(task -> projectId == null || projectId.equals(task.getProjectId()))
                .filter(task -> status == null || status == task.getStatus())
                .filter(task -> assigneeId == null || assigneeId.equals(task.getAssigneeId()))
                .sorted(Comparator.comparing(Task::getCreatedAt).reversed())
                .skip(pageRequest.offset())
                .limit(pageRequest.size())
                .toList();
    }

    @Override
    public boolean deleteById(String id) {
        return store.remove(id) != null;
    }
}