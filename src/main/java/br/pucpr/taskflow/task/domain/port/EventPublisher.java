package br.pucpr.taskflow.task.domain.port;

import br.pucpr.taskflow.task.domain.event.DomainEvent;

/**
 * Porta para publicação de eventos de domínio.
 *
 * <p>A aplicação depende apenas desta abstração. O mecanismo concreto de publicação,
 * como Azure Service Bus, fica isolado na infraestrutura.</p>
 */
public interface EventPublisher {

    /**
     * Publica um evento de domínio.
     *
     * @param event evento a ser publicado.
     */
    void publish(DomainEvent event);
}