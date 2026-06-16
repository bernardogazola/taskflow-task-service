package br.pucpr.taskflow.task.api.error;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.Clock;
import java.util.Objects;
import org.jboss.logging.Logger;

/**
 * Trata exceções inesperadas que não foram cobertas por mappers específicos.
 *
 * <p>A causa real é registrada apenas no servidor. A resposta enviada ao cliente fica
 * genérica para não expor stack trace ou detalhes internos.</p>
 */
@Provider
@Priority(Priorities.USER + 1000)
public class UnexpectedExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOG = Logger.getLogger(UnexpectedExceptionMapper.class);

    private final Clock clock;

    @Context
    UriInfo uriInfo;

    @Inject
    public UnexpectedExceptionMapper(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Override
    public Response toResponse(Throwable exception) {
        if (exception instanceof WebApplicationException webApplicationException) {
            return webApplicationException.getResponse();
        }

        LOG.error("Unexpected error handling request", exception);

        ErrorResponse body = ErrorResponse.of(
                "INTERNAL_ERROR",
                "Erro interno do servidor.",
                requestPath(),
                clock
        );

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(body)
                .build();
    }

    private String requestPath() {
        String path = uriInfo.getPath();
        return path.startsWith("/") ? path : "/" + path;
    }
}