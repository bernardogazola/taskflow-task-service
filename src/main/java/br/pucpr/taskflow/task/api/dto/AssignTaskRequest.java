package br.pucpr.taskflow.task.api.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Dados de entrada para atribuir uma tarefa a um responsável.
 */
@Schema(description = "Dados necessários para atribuir uma tarefa a um responsável.")
public record AssignTaskRequest(

        @Schema(
                description = "Identificador do novo responsável pela tarefa.",
                examples = "22222222-2222-2222-2222-222222222222",
                required = true
        )
        @NotNull
        UUID assigneeId) {
}