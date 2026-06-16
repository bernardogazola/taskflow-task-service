package br.pucpr.taskflow.task.application.features.updatetask;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.pucpr.taskflow.task.domain.exception.TaskNotFound;
import br.pucpr.taskflow.task.domain.model.Task;
import br.pucpr.taskflow.task.domain.model.TaskPriority;
import br.pucpr.taskflow.task.testsupport.InMemoryTaskRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class UpdateTaskHandlerTest {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-06-01T12:00:00Z"),
            ZoneOffset.UTC
    );

    private final InMemoryTaskRepository repository = new InMemoryTaskRepository();
    private final UpdateTaskHandler handler = new UpdateTaskHandler(repository);

    @Test
    void partialUpdateKeepsUntouchedFields() {
        Task task = Task.create(
                "Original",
                "Desc",
                TaskPriority.LOW,
                null,
                "proj-1",
                null,
                UUID.randomUUID(),
                CLOCK
        );
        repository.save(task);

        Task result = handler.handle(
                new UpdateTaskCommand(task.getId(), "Novo título", null, TaskPriority.HIGH, null)
        );

        assertEquals("Novo título", result.getTitle());
        assertEquals("Desc", result.getDescription());
        assertEquals(TaskPriority.HIGH, result.getPriority());
    }

    @Test
    void throwsTaskNotFoundForUnknownId() {
        assertThrows(
                TaskNotFound.class,
                () -> handler.handle(new UpdateTaskCommand("missing", "x", null, null, null))
        );
    }
}