package br.pucpr.taskflow.task.infrastructure.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import br.pucpr.taskflow.task.domain.event.TaskAssigned;
import br.pucpr.taskflow.task.domain.event.TaskCreated;
import br.pucpr.taskflow.task.domain.port.EventPublisher;
import com.azure.messaging.servicebus.ServiceBusClientBuilder;
import com.azure.messaging.servicebus.ServiceBusReceivedMessage;
import com.azure.messaging.servicebus.ServiceBusReceiverClient;
import com.azure.messaging.servicebus.models.ServiceBusReceiveMode;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.junit.jupiter.api.Test;

/**
 * Teste de integração do produtor de eventos com o emulador do Azure Service Bus.
 */
@QuarkusTest
class ServiceBusEventPublisherTest {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-06-01T12:00:00Z"),
            ZoneOffset.UTC
    );

    @Inject
    EventPublisher eventPublisher;

    @Inject
    ServiceBusClientBuilder clientBuilder;

    @Inject
    ObjectMapper objectMapper;

    @ConfigProperty(name = "servicebus.topic")
    String topic;

    @ConfigProperty(name = "servicebus.subscription", defaultValue = "user-notifications")
    String subscription;

    @Test
    void publishesTaskCreatedAndTaskAssignedWithEnvelopeAndProperties() {
        TaskCreated created = TaskCreated.of(
                "task-1",
                "Planejar sprint",
                "proj-1",
                UUID.randomUUID(),
                UUID.randomUUID(),
                CLOCK
        );

        TaskAssigned assigned = TaskAssigned.of(
                "task-2",
                "Revisar contrato",
                UUID.randomUUID(),
                UUID.randomUUID(),
                CLOCK
        );

        eventPublisher.publish(created);
        eventPublisher.publish(assigned);

        Map<String, ServiceBusReceivedMessage> received = drainByMessageId(
                created.eventId().toString(),
                assigned.eventId().toString()
        );

        ServiceBusReceivedMessage createdMsg = received.get(created.eventId().toString());
        assertNotNull(createdMsg);
        assertEquals(created.eventId().toString(), createdMsg.getMessageId());
        assertEquals("TaskCreated", createdMsg.getSubject());
        assertEquals("application/json", createdMsg.getContentType());

        JsonNode createdBody = parse(createdMsg);
        assertEquals(created.eventId().toString(), createdBody.get("eventId").asText());
        assertEquals("TaskCreated", createdBody.get("eventType").asText());
        assertEquals(created.occurredAt(), Instant.parse(createdBody.get("occurredAt").asText()));
        assertEquals(1, createdBody.get("version").asInt());

        JsonNode createdData = createdBody.get("data");
        assertEquals("task-1", createdData.get("taskId").asText());
        assertEquals("Planejar sprint", createdData.get("title").asText());
        assertEquals("proj-1", createdData.get("projectId").asText());
        assertEquals(created.creatorId().toString(), createdData.get("creatorId").asText());
        assertEquals(created.assigneeId().toString(), createdData.get("assigneeId").asText());

        ServiceBusReceivedMessage assignedMsg = received.get(assigned.eventId().toString());
        assertNotNull(assignedMsg);
        assertEquals(assigned.eventId().toString(), assignedMsg.getMessageId());
        assertEquals("TaskAssigned", assignedMsg.getSubject());
        assertEquals("application/json", assignedMsg.getContentType());

        JsonNode assignedBody = parse(assignedMsg);
        assertEquals(assigned.eventId().toString(), assignedBody.get("eventId").asText());
        assertEquals("TaskAssigned", assignedBody.get("eventType").asText());
        assertEquals(assigned.occurredAt(), Instant.parse(assignedBody.get("occurredAt").asText()));
        assertEquals(1, assignedBody.get("version").asInt());

        JsonNode assignedData = assignedBody.get("data");
        assertEquals("task-2", assignedData.get("taskId").asText());
        assertEquals("Revisar contrato", assignedData.get("title").asText());
        assertEquals(assigned.assigneeId().toString(), assignedData.get("assigneeId").asText());
        assertEquals(assigned.assignedBy().toString(), assignedData.get("assignedBy").asText());
    }

    @Test
    void publishesTaskCreatedWithNullAssigneeAsExplicitJsonNull() {
        TaskCreated created = TaskCreated.of(
                "task-3",
                "Tarefa sem responsável",
                "proj-2",
                UUID.randomUUID(),
                null,
                CLOCK
        );

        eventPublisher.publish(created);

        Map<String, ServiceBusReceivedMessage> received = drainByMessageId(created.eventId().toString());

        JsonNode data = parse(received.get(created.eventId().toString())).get("data");

        assertTrue(data.has("assigneeId"));
        assertTrue(data.get("assigneeId").isNull());
    }

    private Map<String, ServiceBusReceivedMessage> drainByMessageId(String... wantedIds) {
        Map<String, ServiceBusReceivedMessage> found = new HashMap<>();

        ServiceBusReceiverClient receiver = clientBuilder
                .receiver()
                .topicName(topic)
                .subscriptionName(subscription)
                .receiveMode(ServiceBusReceiveMode.RECEIVE_AND_DELETE)
                .buildClient();

        try {
            long deadline = System.nanoTime() + Duration.ofSeconds(15).toNanos();

            while (found.size() < wantedIds.length && System.nanoTime() < deadline) {
                for (ServiceBusReceivedMessage message : receiver.receiveMessages(10, Duration.ofSeconds(5))) {
                    found.put(message.getMessageId(), message);
                }
            }
        } finally {
            receiver.close();
        }

        for (String id : wantedIds) {
            if (!found.containsKey(id)) {
                fail("Tempo esgotado esperando a mensagem com messageId=" + id);
            }
        }

        return found;
    }

    private JsonNode parse(ServiceBusReceivedMessage message) {
        try {
            return objectMapper.readTree(message.getBody().toBytes());
        } catch (IOException exception) {
            throw new IllegalStateException("JSON de evento inválido", exception);
        }
    }
}