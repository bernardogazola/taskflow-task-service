package br.pucpr.taskflow.task.application.features.changetaskstatus;

import br.pucpr.taskflow.task.domain.model.TaskStatus;
import java.util.Objects;

/**
 * Comando para alterar o status de uma tarefa.
 *
 * @param id identificador da tarefa.
 * @param status novo status.
 */
public record ChangeTaskStatusCommand(String id, TaskStatus status) {

    public ChangeTaskStatusCommand {
        id = requireText(id, "id");
        status = Objects.requireNonNull(status, "status must not be null");
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}