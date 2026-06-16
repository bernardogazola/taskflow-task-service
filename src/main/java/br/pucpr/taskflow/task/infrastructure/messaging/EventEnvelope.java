package br.pucpr.taskflow.task.infrastructure.messaging;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Envelope de mensagem publicado no Azure Service Bus.
 *
 * <p>Este tipo pertence à infraestrutura porque representa o formato externo da
 * mensagem. O campo {@code data} recebe a carga específica de cada evento.</p>
 *
 * @param eventId identificador único do evento.
 * @param eventType tipo público do evento.
 * @param occurredAt instante em que o evento ocorreu.
 * @param version versão do contrato da mensagem.
 * @param data carga específica do evento.
 */
public record EventEnvelope(UUID eventId,
                            String eventType,
                            Instant occurredAt,
                            int version,
                            Object data) {

    public EventEnvelope {
        eventId = Objects.requireNonNull(eventId, "eventId must not be null");
        eventType = requireText(eventType, "eventType");
        occurredAt = Objects.requireNonNull(occurredAt, "occurredAt must not be null");
        data = Objects.requireNonNull(data, "data must not be null");

        if (version < 1) {
            throw new IllegalArgumentException("version must be greater than zero.");
        }
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}