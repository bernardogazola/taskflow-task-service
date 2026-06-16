package br.pucpr.taskflow.task.domain.exception;

/**
 * Erro lançado quando uma tarefa não é encontrada pelo identificador informado.
 */
public final class TaskNotFound extends DomainException {

    private final String taskId;

    public TaskNotFound(String taskId) {
        super("Task not found: " + requireText(taskId, "taskId"));
        this.taskId = requireText(taskId, "taskId");
    }

    public String getTaskId() {
        return taskId;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}