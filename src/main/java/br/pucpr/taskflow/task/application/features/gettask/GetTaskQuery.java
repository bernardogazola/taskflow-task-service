package br.pucpr.taskflow.task.application.features.gettask;

/**
 * Consulta de tarefa por identificador.
 *
 * @param id identificador da tarefa.
 */
public record GetTaskQuery(String id) {

    public GetTaskQuery {
        id = requireText(id, "id");
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}