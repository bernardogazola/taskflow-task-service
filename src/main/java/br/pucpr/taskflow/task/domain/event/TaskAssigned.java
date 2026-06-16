package br.pucpr.taskflow.task.domain.event;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Evento emitido quando uma tarefa é atribuída a um responsável.
 *
 * @param eventId identificador único do evento.
 * @param occurredAt instante em que a atribuição ocorreu.
 * @param taskId identificador da tarefa atribuída.
 * @param title título da tarefa.
 * @param assigneeId usuário que recebeu a tarefa.
 * @param assignedBy usuário que realizou a atribuição.
 */
public record TaskAssigned(UUID eventId,
                           Instant occurredAt,
                           String taskId,
                           String title,
                           UUID assigneeId,
                           UUID assignedBy) implements DomainEvent {

    public TaskAssigned {
        eventId = Objects.requireNonNull(eventId, "eventId must not be null");
        occurredAt = Objects.requireNonNull(occurredAt, "occurredAt must not be null");
        taskId = requireText(taskId, "taskId");
        title = requireText(title, "title");
        assigneeId = Objects.requireNonNull(assigneeId, "assigneeId must not be null");
        assignedBy = Objects.requireNonNull(assignedBy, "assignedBy must not be null");
    }

    /**
     * Cria um evento de atribuição com identificador próprio e horário controlado pela aplicação.
     */
    public static TaskAssigned of(String taskId,
                                  String title,
                                  UUID assigneeId,
                                  UUID assignedBy,
                                  Clock clock) {
        Objects.requireNonNull(clock, "clock must not be null");

        return new TaskAssigned(
                UUID.randomUUID(),
                Instant.now(clock),
                taskId,
                title,
                assigneeId,
                assignedBy
        );
    }

    @Override
    public int version() {
        return 1;
    }

    @Override
    public String eventType() {
        return "TaskAssigned";
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}