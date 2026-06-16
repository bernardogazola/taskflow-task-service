package br.pucpr.taskflow.task.api.dto;

import br.pucpr.taskflow.task.domain.model.ProjectStatus;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Dados de entrada para atualização parcial de projeto.
 *
 * <p>Campos nulos mantêm o valor atual.</p>
 */
@Schema(description = "Dados para atualização parcial de um projeto. Campos nulos mantêm o valor atual.")
public record UpdateProjectRequest(

        @Schema(
                description = "Novo nome do projeto.",
                examples = "Projeto TaskFlow atualizado",
                nullable = true,
                maxLength = 200
        )
        @Size(max = 200)
        String name,

        @Schema(
                description = "Nova descrição do projeto.",
                examples = "Descrição revisada do projeto.",
                nullable = true,
                maxLength = 1000
        )
        @Size(max = 1000)
        String description,

        @Schema(
                description = "Novo status do projeto.",
                implementation = ProjectStatus.class,
                examples = "ACTIVE",
                nullable = true
        )
        ProjectStatus status) {
}