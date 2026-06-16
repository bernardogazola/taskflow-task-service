package br.pucpr.taskflow.task.infrastructure.config;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import java.time.Clock;

/**
 * Produz o relógio padrão da aplicação.
 *
 * <p>Centralizar o {@link Clock} evita chamadas diretas a {@code Instant.now()} nos
 * casos de uso e facilita testes com horários controlados.</p>
 */
@ApplicationScoped
public class ClockProducer {

    @Produces
    public Clock clock() {
        return Clock.systemUTC();
    }
}