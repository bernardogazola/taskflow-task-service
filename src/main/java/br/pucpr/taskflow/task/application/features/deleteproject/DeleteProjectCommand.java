package br.pucpr.taskflow.task.application.features.deleteproject;

/**
 * Comando de remoção de projeto.
 *
 * @param id identificador do projeto.
 */
public record DeleteProjectCommand(String id) {

    public DeleteProjectCommand {
        id = requireText(id, "id");
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}