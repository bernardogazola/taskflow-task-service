package br.pucpr.taskflow.task.application.features.deletetask;

/**
 * Comando de remoção de tarefa.
 *
 * @param id identificador da tarefa.
 */
public record DeleteTaskCommand(String id) {

    public DeleteTaskCommand {
        id = requireText(id, "id");
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}