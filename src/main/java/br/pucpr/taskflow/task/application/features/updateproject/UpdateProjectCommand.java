package br.pucpr.taskflow.task.application.features.updateproject;

import br.pucpr.taskflow.task.domain.model.ProjectStatus;

/**
 * Comando de atualização parcial de projeto.
 *
 * @param id identificador do projeto.
 * @param name novo nome; pode ser {@code null}.
 * @param description nova descrição; pode ser {@code null}.
 * @param status novo status; pode ser {@code null}.
 */
public record UpdateProjectCommand(String id,
                                   String name,
                                   String description,
                                   ProjectStatus status) {

    public UpdateProjectCommand {
        id = requireText(id, "id");
        name = normalizeOptionalText(name, "name");
        description = normalizeOptionalText(description, "description");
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