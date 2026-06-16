package br.pucpr.taskflow.task.infrastructure.persistence;

import br.pucpr.taskflow.task.domain.model.Task;
import br.pucpr.taskflow.task.domain.model.TaskStatus;
import br.pucpr.taskflow.task.domain.pagination.PageRequest;
import br.pucpr.taskflow.task.domain.port.TaskRepository;
import com.mongodb.client.model.Sorts;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.bson.Document;

/**
 * Adaptador de persistência da porta {@link TaskRepository}.
 *
 * <p>Converte entre domínio e documento MongoDB e mantém a dependência do Panache
 * restrita à infraestrutura. As consultas são paginadas e ordenadas pelas tarefas
 * mais recentes.</p>
 */
@ApplicationScoped
public class TaskMongoRepository implements TaskRepository {

    private final TaskEntityRepository entities;

    @Inject
    public TaskMongoRepository(TaskEntityRepository entities) {
        this.entities = entities;
    }

    @Override
    public Task save(Task task) {
        Objects.requireNonNull(task, "task must not be null");

        TaskDocument document = TaskMapper.toDocument(task);
        entities.persistOrUpdate(document);

        return TaskMapper.toDomain(document);
    }

    @Override
    public Optional<Task> findById(String id) {
        String normalizedId = requireText(id, "id");

        return entities.findByIdOptional(normalizedId)
                .map(TaskMapper::toDomain);
    }

    @Override
    public List<Task> search(String projectId,
                             TaskStatus status,
                             UUID assigneeId,
                             PageRequest pageRequest) {
        Objects.requireNonNull(pageRequest, "pageRequest must not be null");

        Document query = new Document();

        if (projectId != null && !projectId.isBlank()) {
            query.append("projectId", projectId.trim());
        }
        if (status != null) {
            query.append("status", status.name());
        }
        if (assigneeId != null) {
            query.append("assigneeId", assigneeId.toString());
        }

        return entities.mongoCollection()
                .find(query)
                .sort(Sorts.descending("createdAt"))
                .skip(pageRequest.offset())
                .limit(pageRequest.size())
                .into(new ArrayList<>())
                .stream()
                .map(TaskMapper::toDomain)
                .toList();
    }

    @Override
    public boolean deleteById(String id) {
        return entities.deleteById(requireText(id, "id"));
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}