package br.pucpr.taskflow.task.testsupport;

import br.pucpr.taskflow.task.domain.event.DomainEvent;
import br.pucpr.taskflow.task.domain.port.EventPublisher;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Publicador de eventos usado em testes.
 *
 * <p>Registra os eventos publicados e pode ser configurado para lançar erro, permitindo
 * testar a política de publicação não fatal dos handlers.</p>
 */
public class RecordingEventPublisher implements EventPublisher {

    private final List<DomainEvent> published = new ArrayList<>();
    private RuntimeException failure;

    public void failWith(RuntimeException failure) {
        this.failure = Objects.requireNonNull(failure, "failure must not be null");
    }

    @Override
    public void publish(DomainEvent event) {
        Objects.requireNonNull(event, "event must not be null");

        if (failure != null) {
            throw failure;
        }

        published.add(event);
    }

    public List<DomainEvent> published() {
        return List.copyOf(published);
    }
}