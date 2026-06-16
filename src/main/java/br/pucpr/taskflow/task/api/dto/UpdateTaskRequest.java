package br.pucpr.taskflow.task.api.dto;

import br.pucpr.taskflow.task.domain.model.TaskPriority;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Dados de entrada para atualização parcial de tarefa.
 *
 * <p>Campos nulos mantêm o valor atual.</p>
 */
@Schema(description = "Dados para atualização parcial de uma tarefa. Campos nulos mantêm o valor atual.")
public record UpdateTaskRequest(

        @Schema(
                description = "Novo título da tarefa.",
                examples = "Revisar documentação atualizada",
                nullable = true,
                maxLength = 200
        )
        @Size(max = 200)
        String title,

        @Schema(
                description = "Nova descrição da tarefa.",
                examples = "Atualizar documentação da API e validar exemplos no Swagger.",
                nullable = true,
                maxLength = 1000
        )
        @Size(max = 1000)
        String description,

        @Schema(
                description = "Nova prioridade da tarefa.",
                implementation = TaskPriority.class,
                examples = "MEDIUM",
                nullable = true
        )
        TaskPriority priority,

        @Schema(
                description = "Novo prazo da tarefa. Deve ser a data atual ou uma data futura.",
                examples = "2026-07-10",
                nullable = true
        )
        @FutureOrPresent
        LocalDate dueDate) {
}