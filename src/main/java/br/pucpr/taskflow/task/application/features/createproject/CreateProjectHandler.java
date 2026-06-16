package br.pucpr.taskflow.task.application.features.createproject;

import br.pucpr.taskflow.task.domain.model.Project;
import br.pucpr.taskflow.task.domain.port.ProjectRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Clock;
import java.util.Objects;

/**
 * Cria um projeto.
 *
 * <p>Projetos nascem ativos e não emitem eventos de domínio. Eventos são usados apenas
 * para mudanças relevantes em tarefas.</p>
 */
@ApplicationScoped
public class CreateProjectHandler {

    private final ProjectRepository projectRepository;
    private final CreateProjectValidator validator;
    private final Clock clock;

    @Inject
    public CreateProjectHandler(ProjectRepository projectRepository,
                                CreateProjectValidator validator,
                                Clock clock) {
        this.projectRepository = Objects.requireNonNull(projectRepository, "projectRepository must not be null");
        this.validator = Objects.requireNonNull(validator, "validator must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public Project handle(CreateProjectCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        validator.validate(command);

        Project project = Project.create(command.name(), command.description(), command.ownerId(), clock);

        return projectRepository.save(project);
    }
}