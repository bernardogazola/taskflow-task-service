package br.pucpr.taskflow.task.api.error;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.Clock;
import java.util.Objects;

/**
 * Traduz argumentos inválidos para erro de requisição.
 *
 * <p>É uma proteção para validações defensivas feitas em comandos, queries e objetos
 * simples da aplicação.</p>
 */
@Provider
public class IllegalArgumentExceptionMapper implements ExceptionMapper<IllegalArgumentException> {

    private final Clock clock;

    @Context
    UriInfo uriInfo;

    @Inject
    public IllegalArgumentExceptionMapper(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Override
    public Response toResponse(IllegalArgumentException exception) {
        ErrorResponse body = ErrorResponse.of(
                "INVALID_REQUEST",
                "Dados da requisição inválidos.",
                requestPath(),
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
}