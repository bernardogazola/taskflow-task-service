package br.pucpr.taskflow.task.application.features.createproject;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.Objects;

/**
 * Valida regras da criação de projeto.
 *
 * <p>As validações simples já ficam no comando. Esta classe permanece como ponto de
 * extensão para futuras regras de negócio da criação.</p>
 */
@ApplicationScoped
public class CreateProjectValidator {

    public void validate(CreateProjectCommand command) {
        Objects.requireNonNull(command, "command must not be null");
    }
}