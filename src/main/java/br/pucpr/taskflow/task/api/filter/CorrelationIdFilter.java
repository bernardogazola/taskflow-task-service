package br.pucpr.taskflow.task.api.filter;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import java.util.UUID;
import org.jboss.logging.Logger;
import org.jboss.logging.MDC;

/**
 * Filtro de correlação das requisições HTTP.
 *
 * <p>Lê o cabeçalho {@code X-Correlation-Id}, ou gera um novo valor quando ele não é
 * informado. O valor é colocado no MDC para aparecer nos logs, ser propagado nos eventos
 * publicados e também ser devolvido na resposta.</p>
 */
@Provider
public class CorrelationIdFilter implements ContainerRequestFilter, ContainerResponseFilter {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";

    private static final String MDC_KEY = "correlationId";
    private static final int MAX_CORRELATION_ID_LENGTH = 100;
    private static final Logger LOG = Logger.getLogger(CorrelationIdFilter.class);

    @Override
    public void filter(ContainerRequestContext requestContext) {
        String correlationId = normalizeCorrelationId(
                requestContext.getHeaderString(CORRELATION_ID_HEADER)
        );

        requestContext.setProperty(MDC_KEY, correlationId);
        MDC.put(MDC_KEY, correlationId);
    }

    @Override
    public void filter(ContainerRequestContext requestContext,
                       ContainerResponseContext responseContext) {
        Object correlationId = requestContext.getProperty(MDC_KEY);

        if (correlationId != null) {
            responseContext.getHeaders().putSingle(CORRELATION_ID_HEADER, correlationId);
        }

        LOG.infof(
                "%s %s -> %d",
                requestContext.getMethod(),
                requestContext.getUriInfo().getPath(),
                responseContext.getStatus()
        );

        MDC.remove(MDC_KEY);
    }

    private static String normalizeCorrelationId(String value) {
        if (value == null || value.isBlank()) {
            return UUID.randomUUID().toString();
        }

        String normalized = value.trim();

        if (normalized.length() > MAX_CORRELATION_ID_LENGTH) {
            return UUID.randomUUID().toString();
        }

        return normalized;
    }
}