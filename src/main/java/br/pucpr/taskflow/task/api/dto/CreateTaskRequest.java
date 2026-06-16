package br.pucpr.taskflow.task.api.dto;

import br.pucpr.taskflow.task.domain.model.TaskPriority;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Dados de entrada para criação de tarefa.
 */
@Schema(description = "Dados necessários para criar uma nova tarefa.")
public record CreateTaskRequest(

        @Schema(
                description = "Título da tarefa.",
                examples = "Revisar documentação",
                required = true,
                minLength = 1,
                maxLength = 200
        )
        @NotBlank
        @Size(max = 200)
        String title,

        @Schema(
                description = "Descrição da tarefa.",
                examples = "Revisar os endpoints e atualizar o README do serviço.",
                nullable = true,
                maxLength = 1000
        )
        @Size(max = 1000)
        String description,

        @Schema(
                description = "Prioridade da tarefa. Quando nula, o domínio assume MEDIUM.",
                implementation = TaskPriority.class,
                examples = "HIGH",
                nullable = true
        )
        TaskPriority priority,

        @Schema(
                description = "Prazo da tarefa. Deve ser a data atual ou uma data futura.",
                examples = "2026-06-30",
                nullable = true
        )
        @FutureOrPresent
        LocalDate dueDate,

        @Schema(
                description = "Identificador do projeto ao qual a tarefa pertence.",
                examples = "8b9b6b85-83e4-4d4c-bdb5-89df8de3a021",
                required = true,
                minLength = 1,
                maxLength = 255
        )
        @NotBlank
        @Size(max = 255)
        String projectId,

        @Schema(
                description = "Usuário responsável pela tarefa. Pode ser nulo quando a tarefa ainda não tem responsável.",
                examples = "22222222-2222-2222-2222-222222222222",
                nullable = true
        )
        UUID assigneeId) {
}