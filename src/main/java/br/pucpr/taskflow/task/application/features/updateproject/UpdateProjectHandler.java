package br.pucpr.taskflow.task.application.features.updateproject;

import br.pucpr.taskflow.task.domain.exception.ProjectNotFound;
import br.pucpr.taskflow.task.domain.model.Project;
import br.pucpr.taskflow.task.domain.port.ProjectRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;

/**
 * Atualiza parcialmente um projeto.
 */
@ApplicationScoped
public class UpdateProjectHandler {

    private final ProjectRepository projectRepository;

    @Inject
    public UpdateProjectHandler(ProjectRepository projectRepository) {
        this.projectRepository = Objects.requireNonNull(projectRepository, "projectRepository must not be null");
    }

    public Project handle(UpdateProjectCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        Project project = projectRepository.findById(command.id())
                .orElseThrow(() -> new ProjectNotFound(command.id()));

        project.update(command.name(), command.description(), command.status());

        return projectRepository.save(project);
    }
}