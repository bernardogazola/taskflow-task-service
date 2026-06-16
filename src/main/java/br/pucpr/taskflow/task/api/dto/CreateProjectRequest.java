package br.pucpr.taskflow.task.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Dados de entrada para criação de projeto.
 *
 * <p>O dono do projeto não vem no corpo da requisição. Ele é obtido a partir do usuário
 * autenticado no JWT.</p>
 */
@Schema(description = "Dados necessários para criar um novo projeto.")
public record CreateProjectRequest(

        @Schema(
                description = "Nome do projeto.",
                examples = "Projeto TaskFlow",
                required = true,
                minLength = 1,
                maxLength = 200
        )
        @NotBlank
        @Size(max = 200)
        String name,

        @Schema(
                description = "Descrição do projeto.",
                examples = "Projeto para organizar as tarefas da equipe.",
                nullable = true,
                maxLength = 1000
        )
        @Size(max = 1000)
        String description) {
}