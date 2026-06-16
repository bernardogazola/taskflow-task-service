package br.pucpr.taskflow.task.application.features.listprojects;

import br.pucpr.taskflow.task.domain.model.Project;
import br.pucpr.taskflow.task.domain.port.ProjectRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Objects;

/**
 * Lista projetos com filtros opcionais e paginação.
 */
@ApplicationScoped
public class ListProjectsHandler {

    private final ProjectRepository projectRepository;

    @Inject
    public ListProjectsHandler(ProjectRepository projectRepository) {
        this.projectRepository = Objects.requireNonNull(projectRepository, "projectRepository must not be null");
    }

    public List<Project> handle(ListProjectsQuery query) {
        Objects.requireNonNull(query, "query must not be null");

        return projectRepository.search(query.ownerId(), query.status(), query.pageRequest());
    }
}