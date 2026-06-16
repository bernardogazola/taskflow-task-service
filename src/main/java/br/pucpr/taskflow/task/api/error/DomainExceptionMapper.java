package br.pucpr.taskflow.task.api.error;

import br.pucpr.taskflow.task.domain.exception.DomainException;
import br.pucpr.taskflow.task.domain.exception.InvalidStatusTransition;
import br.pucpr.taskflow.task.domain.exception.ProjectNotFound;
import br.pucpr.taskflow.task.domain.exception.TaskNotFound;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.Clock;
import java.util.Objects;

/**
 * Traduz exceções de negócio para respostas HTTP padronizadas.
 *
 * <p>A camada de domínio não conhece HTTP. Este mapper faz a ponte entre as exceções
 * de negócio e o contrato público da API.</p>
 */
@Provider
public class DomainExceptionMapper implements ExceptionMapper<DomainException> {

    private final Clock clock;

    @Context
    UriInfo uriInfo;

    @Inject
    public DomainExceptionMapper(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Override
    public Response toResponse(DomainException exception) {
        Mapped mapped = switch (exception) {
            case ProjectNotFound ignored ->
                    new Mapped(Response.Status.NOT_FOUND, "PROJECT_NOT_FOUND", "Projeto não encontrado.");
            case TaskNotFound ignored ->
                    new Mapped(Response.Status.NOT_FOUND, "TASK_NOT_FOUND", "Tarefa não encontrada.");
            case InvalidStatusTransition ignored ->
                    new Mapped(Response.Status.CONFLICT, "INVALID_STATUS_TRANSITION", "Transição de status inválida.");
        };

        ErrorResponse body = ErrorResponse.of(
                mapped.code(),
                mapped.message(),
                requestPath(),
                clock
        );

        return Response.status(mapped.status())
                .entity(body)
                .build();
    }

    private String requestPath() {
        String path = uriInfo.getPath();
        return path.startsWith("/") ? path : "/" + path;
    }

    private record Mapped(Response.Status status, String code, String message) {
    }
}