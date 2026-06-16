package br.pucpr.taskflow.task.application.features.getproject;

import br.pucpr.taskflow.task.domain.exception.ProjectNotFound;
import br.pucpr.taskflow.task.domain.model.Project;
import br.pucpr.taskflow.task.domain.port.ProjectRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;

/**
 * Busca um projeto pelo identificador.
 */
@ApplicationScoped
public class GetProjectHandler {

    private final ProjectRepository projectRepository;

    @Inject
    public GetProjectHandler(ProjectRepository projectRepository) {
        this.projectRepository = Objects.requireNonNull(projectRepository, "projectRepository must not be null");
    }

    public Project handle(GetProjectQuery query) {
        Objects.requireNonNull(query, "query must not be null");

        return projectRepository.findById(query.projectId())
                .orElseThrow(() -> new ProjectNotFound(query.projectId()));
    }
}