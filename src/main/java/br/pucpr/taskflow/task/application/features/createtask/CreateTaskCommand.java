package br.pucpr.taskflow.task.application.features.createtask;

import br.pucpr.taskflow.task.domain.model.TaskPriority;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Comando para criar uma tarefa.
 *
 * @param title título da tarefa.
 * @param description descrição da tarefa; pode ser {@code null}.
 * @param priority prioridade da tarefa; pode ser {@code null}.
 * @param dueDate prazo da tarefa; pode ser {@code null}.
 * @param projectId projeto ao qual a tarefa pertence.
 * @param assigneeId responsável inicial; pode ser {@code null}.
 * @param creatorId usuário que criou a tarefa.
 */
public record CreateTaskCommand(String title,
                                String description,
                                TaskPriority priority,
                                LocalDate dueDate,
                                String projectId,
                                UUID assigneeId,
                                UUID creatorId) {

    public CreateTaskCommand {
        title = requireText(title, "title");
        description = normalizeOptionalText(description, "description");
        projectId = requireText(projectId, "projectId");
        creatorId = Objects.requireNonNull(creatorId, "creatorId must not be null");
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