package br.pucpr.taskflow.task.application.features.gettask;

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

class GetTaskHandlerTest {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-06-01T12:00:00Z"),
            ZoneOffset.UTC
    );

    private final InMemoryTaskRepository repository = new InMemoryTaskRepository();
    private final GetTaskHandler handler = new GetTaskHandler(repository);

    @Test
    void returnsExistingTask() {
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
        repository.save(task);

        Task result = handler.handle(new GetTaskQuery(task.getId()));

        assertEquals(task.getId(), result.getId());
    }

    @Test
    void throwsTaskNotFoundForUnknownId() {
        assertThrows(
                TaskNotFound.class,
                () -> handler.handle(new GetTaskQuery("missing"))
        );
    }
}