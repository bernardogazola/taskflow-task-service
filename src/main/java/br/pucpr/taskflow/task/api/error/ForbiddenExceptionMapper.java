package br.pucpr.taskflow.task.api.error;

import io.quarkus.security.ForbiddenException;
import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.Clock;
import java.util.Objects;

/**
 * Traduz negações de autorização para o envelope padrão da API.
 */
@Provider
@Priority(Priorities.AUTHENTICATION)
public class ForbiddenExceptionMapper implements ExceptionMapper<ForbiddenException> {

    private final Clock clock;

    @Context
    UriInfo uriInfo;

    @Inject
    public ForbiddenExceptionMapper(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Override
    public Response toResponse(ForbiddenException exception) {
        ErrorResponse body = ErrorResponse.of(
                "FORBIDDEN",
                "Acesso negado.",
                requestPath(),
                clock
        );

        return Response.status(Response.Status.FORBIDDEN)
                .entity(body)
                .build();
    }

    private String requestPath() {
        String path = uriInfo.getPath();
        return path.startsWith("/") ? path : "/" + path;
    }
}