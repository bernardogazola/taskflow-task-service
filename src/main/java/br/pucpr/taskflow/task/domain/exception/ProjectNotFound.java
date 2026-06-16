package br.pucpr.taskflow.task.domain.exception;

/**
 * Erro lançado quando um projeto não é encontrado pelo identificador informado.
 */
public final class ProjectNotFound extends DomainException {

    private final String projectId;

    public ProjectNotFound(String projectId) {
        super("Project not found: " + requireText(projectId, "projectId"));
        this.projectId = requireText(projectId, "projectId");
    }

    public String getProjectId() {
        return projectId;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}