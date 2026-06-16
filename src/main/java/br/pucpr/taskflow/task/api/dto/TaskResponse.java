package br.pucpr.taskflow.task.api.dto;

import br.pucpr.taskflow.task.domain.model.Task;
import br.pucpr.taskflow.task.domain.model.TaskPriority;
import br.pucpr.taskflow.task.domain.model.TaskStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Representação pública de uma tarefa.
 */
@Schema(description = "Tarefa retornada pela API.")
public record TaskResponse(

        @Schema(
                description = "Identificador da tarefa.",
                examples = "e6a5d0d5-4a97-4d9b-9a0d-51d82d2b9c91",
                readOnly = true
        )
        String id,

        @Schema(
                description = "Título da tarefa.",
                examples = "Revisar documentação",
                readOnly = true
        )
        String title,

        @Schema(
                description = "Descrição da tarefa.",
                examples = "Revisar os endpoints e atualizar o README do serviço.",
                nullable = true,
                readOnly = true
        )
        String description,

        @Schema(
                description = "Status atual da tarefa.",
                implementation = TaskStatus.class,
                readOnly = true
        )
        TaskStatus status,

        @Schema(
                description = "Prioridade da tarefa.",
                implementation = TaskPriority.class,
                readOnly = true
        )
        TaskPriority priority,

        @Schema(
                description = "Prazo da tarefa.",
                examples = "2026-06-30",
                nullable = true,
                readOnly = true
        )
        LocalDate dueDate,

        @Schema(
                description = "Usuário responsável pela tarefa.",
                examples = "22222222-2222-2222-2222-222222222222",
                nullable = true,
                readOnly = true
        )
        UUID assigneeId,

        @Schema(
                description = "Projeto ao qual a tarefa pertence.",
                examples = "8b9b6b85-83e4-4d4c-bdb5-89df8de3a021",
                readOnly = true
        )
        String projectId,

        @Schema(
                description = "Instante de criação da tarefa, em UTC.",
                examples = "2026-06-15T12:30:00Z",
                readOnly = true
        )
        Instant createdAt) {

    public static TaskResponse from(Task task) {
        Objects.requireNonNull(task, "task must not be null");

        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.getAssigneeId(),
                task.getProjectId(),
                task.getCreatedAt()
        );
    }
}