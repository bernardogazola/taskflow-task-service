package br.pucpr.taskflow.task.testsupport;

import br.pucpr.taskflow.task.domain.model.Project;
import br.pucpr.taskflow.task.domain.model.ProjectStatus;
import br.pucpr.taskflow.task.domain.pagination.PageRequest;
import br.pucpr.taskflow.task.domain.port.ProjectRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementação em memória da porta {@link ProjectRepository} para testes de unidade.
 */
public class InMemoryProjectRepository implements ProjectRepository {

    private final Map<String, Project> store = new ConcurrentHashMap<>();

    @Override
    public Project save(Project project) {
        Objects.requireNonNull(project, "project must not be null");

        store.put(project.getId(), project);
        return project;
    }

    @Override
    public Optional<Project> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Project> search(UUID ownerId, ProjectStatus status, PageRequest pageRequest) {
        Objects.requireNonNull(pageRequest, "pageRequest must not be null");

        return store.values()
                .stream()
                .filter(project -> ownerId == null || ownerId.equals(project.getOwnerId()))
                .filter(project -> status == null || status == project.getStatus())
                .sorted(Comparator.comparing(Project::getCreatedAt).reversed())
                .skip(pageRequest.offset())
                .limit(pageRequest.size())
                .toList();
    }

    @Override
    public boolean deleteById(String id) {
        return store.remove(id) != null;
    }
}