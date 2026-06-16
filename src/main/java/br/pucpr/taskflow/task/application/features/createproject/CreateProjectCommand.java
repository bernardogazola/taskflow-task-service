package br.pucpr.taskflow.task.application.features.createproject;

import java.util.Objects;
import java.util.UUID;

/**
 * Comando de criação de projeto.
 *
 * @param name nome do projeto.
 * @param description descrição do projeto; pode ser {@code null}.
 * @param ownerId usuário dono do projeto.
 */
public record CreateProjectCommand(String name, String description, UUID ownerId) {

    public CreateProjectCommand {
        name = requireText(name, "name");
        description = normalizeOptionalText(description, "description");
        ownerId = Objects.requireNonNull(ownerId, "ownerId must not be null");
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }

    private static String normalizeOptionalText(String value, String fieldName) {
        if (value == null) {
            return null;
        }
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}