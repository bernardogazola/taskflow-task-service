package br.pucpr.taskflow.task.api.error;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Detalhe de validação de um campo específico.
 */
@Schema(description = "Detalhe de uma violação de validação em um campo.")
public record FieldError(

        @Schema(description = "Nome do campo inválido.", examples = "title")
        String field,

        @Schema(description = "Mensagem de validação.", examples = "não pode estar em branco")
        String message) {

    public FieldError {
        field = requireText(field, "field");
        message = requireText(message, "message");
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}