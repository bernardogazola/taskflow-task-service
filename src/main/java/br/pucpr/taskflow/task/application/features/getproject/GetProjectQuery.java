package br.pucpr.taskflow.task.application.features.getproject;

/**
 * Consulta de projeto por identificador.
 *
 * @param projectId identificador do projeto.
 */
public record GetProjectQuery(String projectId) {

    public GetProjectQuery {
        projectId = requireText(projectId, "projectId");
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}