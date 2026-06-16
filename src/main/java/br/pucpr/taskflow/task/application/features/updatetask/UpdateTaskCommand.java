package br.pucpr.taskflow.task.application.features.updatetask;

import br.pucpr.taskflow.task.domain.model.TaskPriority;
import java.time.LocalDate;

/**
 * Comando de atualização parcial de tarefa.
 *
 * @param id identificador da tarefa.
 * @param title novo título; pode ser {@code null}.
 * @param description nova descrição; pode ser {@code null}.
 * @param priority nova prioridade; pode ser {@code null}.
 * @param dueDate novo prazo; pode ser {@code null}.
 */
public record UpdateTaskCommand(String id,
                                String title,
                                String description,
                                TaskPriority priority,
                                LocalDate dueDate) {

    public UpdateTaskCommand {
        id = requireText(id, "id");
        title = normalizeOptionalText(title, "title");
        description = normalizeOptionalText(description, "description");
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