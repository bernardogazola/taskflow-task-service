package br.pucpr.taskflow.task.infrastructure.persistence;

import br.pucpr.taskflow.task.domain.model.Project;
import br.pucpr.taskflow.task.domain.model.ProjectStatus;
import br.pucpr.taskflow.task.domain.pagination.PageRequest;
import br.pucpr.taskflow.task.domain.port.ProjectRepository;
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
 * Adaptador de persistência da porta {@link ProjectRepository}.
 *
 * <p>Converte entre domínio e documento MongoDB e mantém a dependência do Panache
 * restrita à infraestrutura. As consultas são paginadas e ordenadas pelos projetos
 * mais recentes.</p>
 */
@ApplicationScoped
public class ProjectMongoRepository implements ProjectRepository {

    private final ProjectEntityRepository entities;

    @Inject
    public ProjectMongoRepository(ProjectEntityRepository entities) {
        this.entities = entities;
    }

    @Override
    public Project save(Project project) {
        Objects.requireNonNull(project, "project must not be null");

        ProjectDocument document = ProjectMapper.toDocument(project);
        entities.persistOrUpdate(document);

        return ProjectMapper.toDomain(document);
    }

    @Override
    public Optional<Project> findById(String id) {
        String normalizedId = requireText(id, "id");

        return entities.findByIdOptional(normalizedId)
                .map(ProjectMapper::toDomain);
    }

    @Override
    public List<Project> search(UUID ownerId, ProjectStatus status, PageRequest pageRequest) {
        Objects.requireNonNull(pageRequest, "pageRequest must not be null");

        Document query = new Document();

        if (ownerId != null) {
            query.append("ownerId", ownerId.toString());
        }
        if (status != null) {
            query.append("status", status.name());
        }

        return entities.mongoCollection()
                .find(query)
                .sort(Sorts.descending("createdAt"))
                .skip(pageRequest.offset())
                .limit(pageRequest.size())
                .into(new ArrayList<>())
                .stream()
                .map(ProjectMapper::toDomain)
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