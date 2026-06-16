package br.pucpr.taskflow.task.infrastructure.messaging;

import br.pucpr.taskflow.task.domain.event.DomainEvent;
import br.pucpr.taskflow.task.domain.event.TaskAssigned;
import br.pucpr.taskflow.task.domain.event.TaskCreated;
import br.pucpr.taskflow.task.domain.port.EventPublisher;
import br.pucpr.taskflow.task.infrastructure.config.ServiceBusConfig;
import com.azure.core.util.BinaryData;
import com.azure.messaging.servicebus.ServiceBusMessage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import org.jboss.logging.Logger;
import org.jboss.logging.MDC;

/**
 * Publica eventos de domínio no Azure Service Bus.
 *
 * <p>O adaptador converte eventos do domínio para o envelope usado na mensageria,
 * serializa o conteúdo em JSON e envia a mensagem para o tópico configurado.</p>
 */
@ApplicationScoped
public class ServiceBusEventPublisher implements EventPublisher {

    private static final Logger LOG = Logger.getLogger(ServiceBusEventPublisher.class);

    private static final String CONTENT_TYPE_JSON = "application/json";
    private static final String CORRELATION_ID_KEY = "correlationId";

    private final ServiceBusConfig serviceBus;
    private final ObjectMapper objectMapper;

    @Inject
    public ServiceBusEventPublisher(ServiceBusConfig serviceBus, ObjectMapper objectMapper) {
        this.serviceBus = Objects.requireNonNull(serviceBus, "serviceBus must not be null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper must not be null");
    }

    @Override
    public void publish(DomainEvent event) {
        Objects.requireNonNull(event, "event must not be null");

        EventEnvelope envelope = new EventEnvelope(
                event.eventId(),
                event.eventType(),
                event.occurredAt(),
                event.version(),
                dataOf(event)
        );

        ServiceBusMessage message = new ServiceBusMessage(BinaryData.fromString(serialize(envelope)))
                .setMessageId(event.eventId().toString())
                .setSubject(event.eventType())
                .setContentType(CONTENT_TYPE_JSON);

        Object correlationId = MDC.get(CORRELATION_ID_KEY);
        if (correlationId != null && !correlationId.toString().isBlank()) {
            message.setCorrelationId(correlationId.toString());
        }

        serviceBus.sender().sendMessage(message);

        LOG.infof("Event published: type=%s eventId=%s", event.eventType(), event.eventId());
    }

    private static Object dataOf(DomainEvent event) {
        return switch (event) {
            case TaskCreated created -> new TaskCreatedData(
                    created.taskId(),
                    created.title(),
                    created.projectId(),
                    created.creatorId(),
                    created.assigneeId()
            );
            case TaskAssigned assigned -> new TaskAssignedData(
                    assigned.taskId(),
                    assigned.title(),
                    assigned.assigneeId(),
                    assigned.assignedBy()
            );
        };
    }

    private String serialize(EventEnvelope envelope) {
        try {
            return objectMapper.writeValueAsString(envelope);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to serialize domain event " + envelope.eventType(), exception);
        }
    }
}