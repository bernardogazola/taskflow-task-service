package br.pucpr.taskflow.task.api.error;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Envelope padrão de erro da API.
 *
 * <p>O {@code code} é estável e fica em inglês para facilitar tratamento pelo frontend.
 * A {@code message} é voltada ao usuário e fica em português. A lista {@code details}
 * aparece apenas em erros de validação.</p>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Envelope padrão de erro da API.")
public record ErrorResponse(

        @Schema(description = "Código estável do erro.", examples = "VALIDATION_ERROR")
        String code,

        @Schema(description = "Mensagem legível ao usuário.", examples = "Erro de validação nos dados informados.")
        String message,

        @Schema(description = "Instante em que o erro foi gerado, em UTC.", examples = "2026-06-15T12:30:00Z")
        Instant timestamp,

        @Schema(description = "Caminho da requisição que originou o erro.", examples = "/tasks")
        String path,

        @Schema(description = "Detalhes por campo, presentes apenas em erros de validação.", nullable = true)
        List<FieldError> details) {

    public ErrorResponse {
        code = requireText(code, "code");
        message = requireText(message, "message");
        timestamp = Objects.requireNonNull(timestamp, "timestamp must not be null");
        path = normalizePath(path);
        details = details == null ? null : List.copyOf(details);
    }

    public static ErrorResponse of(String code, String message, String path, Clock clock) {
        Objects.requireNonNull(clock, "clock must not be null");

        return new ErrorResponse(code, message, Instant.now(clock), path, null);
    }

    public static ErrorResponse of(String code,
                                   String message,
                                   String path,
                                   List<FieldError> details,
                                   Clock clock) {
        Objects.requireNonNull(clock, "clock must not be null");

        return new ErrorResponse(code, message, Instant.now(clock), path, details);
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }

    private static String normalizePath(String path) {
        String normalized = requireText(path, "path");
        return normalized.startsWith("/") ? normalized : "/" + normalized;
    }
}