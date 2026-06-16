package br.pucpr.taskflow.task.infrastructure.messaging;

import java.util.Objects;
import java.util.UUID;

/**
 * Carga do evento de atribuição de tarefa.
 *
 * @param taskId identificador da tarefa.
 * @param title título da tarefa.
 * @param assigneeId usuário que recebeu a tarefa.
 * @param assignedBy usuário que realizou a atribuição.
 */
public record TaskAssignedData(String taskId,
                               String title,
                               UUID assigneeId,
                               UUID assignedBy) {

    public TaskAssignedData {
        taskId = requireText(taskId, "taskId");
        title = requireText(title, "title");
        assigneeId = Objects.requireNonNull(assigneeId, "assigneeId must not be null");
        assignedBy = Objects.requireNonNull(assignedBy, "assignedBy must not be null");
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}