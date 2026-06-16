package br.pucpr.taskflow.task.application.features.assigntask;

import java.util.Objects;
import java.util.UUID;

/**
 * Comando para atribuir ou reatribuir uma tarefa a um responsável.
 *
 * @param taskId tarefa que será atribuída.
 * @param assigneeId novo responsável pela tarefa.
 * @param assignedBy usuário que realizou a atribuição.
 */
public record AssignTaskCommand(String taskId, UUID assigneeId, UUID assignedBy) {

    public AssignTaskCommand {
        taskId = requireText(taskId, "taskId");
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