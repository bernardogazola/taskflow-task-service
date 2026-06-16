package br.pucpr.taskflow.task.api.error;

import io.quarkus.security.AuthenticationFailedException;
import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.Clock;
import java.util.Objects;

/**
 * Traduz falhas de autenticação para o envelope padrão da API.
 *
 * <p>É usado quando o token enviado está inválido, expirado ou malformado.</p>
 */
@Provider
@Priority(Priorities.AUTHENTICATION)
public class AuthenticationFailedExceptionMapper
        implements ExceptionMapper<AuthenticationFailedException> {

    private final Clock clock;

    @Context
    UriInfo uriInfo;

    @Inject
    public AuthenticationFailedExceptionMapper(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Override
    public Response toResponse(AuthenticationFailedException exception) {
        ErrorResponse body = ErrorResponse.of(
                "UNAUTHORIZED",
                "Token inválido ou expirado.",
                requestPath(),
                clock
        );

        return Response.status(Response.Status.UNAUTHORIZED)
                .header(HttpHeaders.WWW_AUTHENTICATE, "Bearer")
                .entity(body)
                .build();
    }

    private String requestPath() {
        String path = uriInfo.getPath();
        return path.startsWith("/") ? path : "/" + path;
    }
}