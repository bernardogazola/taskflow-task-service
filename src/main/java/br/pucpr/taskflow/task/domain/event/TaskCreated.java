package br.pucpr.taskflow.task.domain.event;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Evento emitido quando uma tarefa é criada.
 *
 * <p>A tarefa pode nascer sem responsável. Nesse caso, {@code assigneeId} fica nulo e
 * o consumidor decide que nenhuma notificação de atribuição deve ser criada.</p>
 *
 * @param eventId identificador único do evento.
 * @param occurredAt instante em que a tarefa foi criada.
 * @param taskId identificador da tarefa criada.
 * @param title título da tarefa.
 * @param projectId projeto ao qual a tarefa pertence.
 * @param creatorId usuário que criou a tarefa.
 * @param assigneeId responsável inicial da tarefa; pode ser {@code null}.
 */
public record TaskCreated(UUID eventId,
                          Instant occurredAt,
                          String taskId,
                          String title,
                          String projectId,
                          UUID creatorId,
                          UUID assigneeId) implements DomainEvent {

    public TaskCreated {
        eventId = Objects.requireNonNull(eventId, "eventId must not be null");
        occurredAt = Objects.requireNonNull(occurredAt, "occurredAt must not be null");
        taskId = requireText(taskId, "taskId");
        title = requireText(title, "title");
        projectId = requireText(projectId, "projectId");
        creatorId = Objects.requireNonNull(creatorId, "creatorId must not be null");
    }

    /**
     * Cria um evento de criação com identificador próprio e horário controlado pela aplicação.
     */
    public static TaskCreated of(String taskId,
                                 String title,
                                 String projectId,
                                 UUID creatorId,
                                 UUID assigneeId,
                                 Clock clock) {
        Objects.requireNonNull(clock, "clock must not be null");

        return new TaskCreated(
                UUID.randomUUID(),
                Instant.now(clock),
                taskId,
                title,
                projectId,
                creatorId,
                assigneeId
        );
    }

    @Override
    public int version() {
        return 1;
    }

    @Override
    public String eventType() {
        return "TaskCreated";
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}