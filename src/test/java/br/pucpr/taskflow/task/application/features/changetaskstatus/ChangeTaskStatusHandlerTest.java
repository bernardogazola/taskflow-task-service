package br.pucpr.taskflow.task.application.features.changetaskstatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.pucpr.taskflow.task.domain.exception.InvalidStatusTransition;
import br.pucpr.taskflow.task.domain.exception.TaskNotFound;
import br.pucpr.taskflow.task.domain.model.Task;
import br.pucpr.taskflow.task.domain.model.TaskPriority;
import br.pucpr.taskflow.task.domain.model.TaskStatus;
import br.pucpr.taskflow.task.testsupport.InMemoryTaskRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ChangeTaskStatusHandlerTest {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-06-01T12:00:00Z"),
            ZoneOffset.UTC
    );

    private final InMemoryTaskRepository repository = new InMemoryTaskRepository();
    private final ChangeTaskStatusHandler handler = new ChangeTaskStatusHandler(repository);

    private Task seedTask() {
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
        return repository.save(task);
    }

    @Test
    void allowsPendingToInProgress() {
        Task task = seedTask();

        Task result = handler.handle(new ChangeTaskStatusCommand(task.getId(), TaskStatus.IN_PROGRESS));

        assertEquals(TaskStatus.IN_PROGRESS, result.getStatus());
    }

    @Test
    void rejectsDoneToAnything() {
        Task task = seedTask();

        handler.handle(new ChangeTaskStatusCommand(task.getId(), TaskStatus.DONE));

        assertThrows(
                InvalidStatusTransition.class,
                () -> handler.handle(new ChangeTaskStatusCommand(task.getId(), TaskStatus.PENDING))
        );
    }

    @Test
    void throwsTaskNotFoundForUnknownId() {
        assertThrows(
                TaskNotFound.class,
                () -> handler.handle(new ChangeTaskStatusCommand("missing", TaskStatus.DONE))
        );
    }
}