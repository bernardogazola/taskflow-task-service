package br.pucpr.taskflow.task.api.error;

import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.Clock;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Traduz falhas de Bean Validation para o envelope padrão da API.
 */
@Provider
public class ValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    private final Clock clock;

    @Context
    UriInfo uriInfo;

    @Inject
    public ValidationExceptionMapper(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        List<FieldError> details = exception.getConstraintViolations()
                .stream()
                .map(violation -> new FieldError(lastNode(violation), violation.getMessage()))
                .sorted(Comparator.comparing(FieldError::field))
                .toList();

        ErrorResponse body = ErrorResponse.of(
                "VALIDATION_ERROR",
                "Erro de validação nos dados informados.",
                requestPath(),
                details,
                clock
        );

        return Response.status(Response.Status.BAD_REQUEST)
                .entity(body)
                .build();
    }

    private String requestPath() {
        String path = uriInfo.getPath();
        return path.startsWith("/") ? path : "/" + path;
    }

    private static String lastNode(ConstraintViolation<?> violation) {
        String field = null;

        for (var node : violation.getPropertyPath()) {
            field = node.getName();
        }

        return field == null ? "request" : field;
    }
}