package br.pucpr.taskflow.task.domain.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Evento de domínio publicado pelo Task Service.
 *
 * <p>Todo evento possui um identificador próprio, o instante em que ocorreu, uma versão
 * de contrato e um tipo. Os dados específicos ficam nas implementações concretas, como
 * criação e atribuição de tarefa.</p>
 */
public sealed interface DomainEvent permits TaskCreated, TaskAssigned {

    /**
     * Identificador único do evento.
     */
    UUID eventId();

    /**
     * Instante em que o evento ocorreu.
     */
    Instant occurredAt();

    /**
     * Versão do contrato do evento.
     */
    int version();

    /**
     * Nome público do evento.
     */
    String eventType();
}