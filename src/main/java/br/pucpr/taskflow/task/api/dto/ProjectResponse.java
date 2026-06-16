package br.pucpr.taskflow.task.api.dto;

import br.pucpr.taskflow.task.domain.model.Project;
import br.pucpr.taskflow.task.domain.model.ProjectStatus;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Representação pública de um projeto.
 */
@Schema(description = "Projeto retornado pela API.")
public record ProjectResponse(

        @Schema(
                description = "Identificador do projeto.",
                examples = "8b9b6b85-83e4-4d4c-bdb5-89df8de3a021",
                readOnly = true
        )
        String id,

        @Schema(
                description = "Nome do projeto.",
                examples = "Projeto TaskFlow",
                readOnly = true
        )
        String name,

        @Schema(
                description = "Descrição do projeto.",
                examples = "Projeto para organizar as tarefas da equipe.",
                nullable = true,
                readOnly = true
        )
        String description,

        @Schema(
                description = "Identificador do usuário dono do projeto.",
                examples = "11111111-1111-1111-1111-111111111111",
                readOnly = true
        )
        UUID ownerId,

        @Schema(
                description = "Status do projeto.",
                implementation = ProjectStatus.class,
                readOnly = true
        )
        ProjectStatus status,

        @Schema(
                description = "Instante de criação do projeto, em UTC.",
                examples = "2026-06-15T12:30:00Z",
                readOnly = true
        )
        Instant createdAt) {

    public static ProjectResponse from(Project project) {
        Objects.requireNonNull(project, "project must not be null");

        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getOwnerId(),
                project.getStatus(),
                project.getCreatedAt()
        );
    }
}