package br.pucpr.taskflow.task.application.features.deleteproject;

import br.pucpr.taskflow.task.domain.exception.ProjectNotFound;
import br.pucpr.taskflow.task.domain.port.ProjectRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;

/**
 * Remove um projeto.
 *
 * <p>A remoção é direta. Caso o identificador não exista, o caso de uso lança erro
 * de projeto não encontrado.</p>
 */
@ApplicationScoped
public class DeleteProjectHandler {

    private final ProjectRepository projectRepository;

    @Inject
    public DeleteProjectHandler(ProjectRepository projectRepository) {
        this.projectRepository = Objects.requireNonNull(projectRepository, "projectRepository must not be null");
    }

    public void handle(DeleteProjectCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        if (!projectRepository.deleteById(command.id())) {
            throw new ProjectNotFound(command.id());
        }
    }
}