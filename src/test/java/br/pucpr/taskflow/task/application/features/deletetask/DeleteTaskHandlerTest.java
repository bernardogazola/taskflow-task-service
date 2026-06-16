package br.pucpr.taskflow.task.application.features.deletetask;

import static org.junit.jupiter.api.Assertions.assertFalse;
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

class DeleteTaskHandlerTest {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-06-01T12:00:00Z"),
            ZoneOffset.UTC
    );

    private final InMemoryTaskRepository repository = new InMemoryTaskRepository();
    private final DeleteTaskHandler handler = new DeleteTaskHandler(repository);

    @Test
    void deletesExistingTask() {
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

        handler.handle(new DeleteTaskCommand(task.getId()));

        assertFalse(repository.findById(task.getId()).isPresent());
    }

    @Test
    void throwsTaskNotFoundForUnknownId() {
        assertThrows(
                TaskNotFound.class,
                () -> handler.handle(new DeleteTaskCommand("missing"))
        );
    }
}