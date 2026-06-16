package br.pucpr.taskflow.task.application.features.createtask;

import br.pucpr.taskflow.task.domain.exception.ProjectNotFound;
import br.pucpr.taskflow.task.domain.port.ProjectRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;

/**
 * Valida regras da criação de tarefa.
 *
 * <p>Além das validações simples feitas pelo comando, confirma que o projeto informado
 * existe antes de criar a tarefa.</p>
 */
@ApplicationScoped
public class CreateTaskValidator {

    private final ProjectRepository projectRepository;

    @Inject
    public CreateTaskValidator(ProjectRepository projectRepository) {
        this.projectRepository = Objects.requireNonNull(projectRepository, "projectRepository must not be null");
    }

    public void validate(CreateTaskCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        if (projectRepository.findById(command.projectId()).isEmpty()) {
            throw new ProjectNotFound(command.projectId());
        }
    }
}