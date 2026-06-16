package br.pucpr.taskflow.task.application.features.assigntask;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.pucpr.taskflow.task.domain.event.DomainEvent;
import br.pucpr.taskflow.task.domain.event.TaskAssigned;
import br.pucpr.taskflow.task.domain.exception.TaskNotFound;
import br.pucpr.taskflow.task.domain.model.Task;
import br.pucpr.taskflow.task.domain.model.TaskPriority;
import br.pucpr.taskflow.task.testsupport.InMemoryTaskRepository;
import br.pucpr.taskflow.task.testsupport.RecordingEventPublisher;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AssignTaskHandlerTest {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-06-01T12:00:00Z"),
            ZoneOffset.UTC
    );

    private final InMemoryTaskRepository repository = new InMemoryTaskRepository();
    private final RecordingEventPublisher publisher = new RecordingEventPublisher();
    private final AssignTaskHandler handler = new AssignTaskHandler(repository, publisher, CLOCK);

    @Test
    void assignsAndPublishesTaskAssigned() {
        Task task = Task.create(
                "Tarefa",
                null,
                TaskPriority.MEDIUM,
                null,
                "proj-1",
                null,
                UUID.randomUUID(),
                CLOCK
        );
        task.pullDomainEvents();
        repository.save(task);

        UUID assignee = UUID.randomUUID();
        UUID assigner = UUID.randomUUID();

        Task result = handler.handle(new AssignTaskCommand(task.getId(), assignee, assigner));

        assertEquals(assignee, result.getAssigneeId());

        List<DomainEvent> events = publisher.published();

        assertEquals(1, events.size());
        TaskAssigned event = assertInstanceOf(TaskAssigned.class, events.get(0));
        assertEquals(task.getId(), event.taskId());
        assertEquals(assignee, event.assigneeId());
        assertEquals(assigner, event.assignedBy());
    }

    @Test
    void throwsTaskNotFoundForUnknownId() {
        assertThrows(
                TaskNotFound.class,
                () -> handler.handle(new AssignTaskCommand("missing", UUID.randomUUID(), UUID.randomUUID()))
        );
    }
}