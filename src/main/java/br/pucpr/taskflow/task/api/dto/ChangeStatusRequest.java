package br.pucpr.taskflow.task.api.dto;

import br.pucpr.taskflow.task.domain.model.TaskStatus;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Dados de entrada para alterar o status de uma tarefa.
 */
@Schema(description = "Dados necessários para alterar o status de uma tarefa.")
public record ChangeStatusRequest(

        @Schema(
                description = "Novo status da tarefa.",
                implementation = TaskStatus.class,
                examples = "IN_PROGRESS",
                required = true
        )
        @NotNull
        TaskStatus status) {
}