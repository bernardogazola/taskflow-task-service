package br.pucpr.taskflow.task.application.features.listtasks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.pucpr.taskflow.task.domain.model.Task;
import br.pucpr.taskflow.task.domain.model.TaskPriority;
import br.pucpr.taskflow.task.domain.model.TaskStatus;
import br.pucpr.taskflow.task.domain.pagination.PageRequest;
import br.pucpr.taskflow.task.testsupport.InMemoryTaskRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ListTasksHandlerTest {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-06-01T12:00:00Z"),
            ZoneOffset.UTC
    );

    private static final PageRequest FIRST_PAGE = PageRequest.of(0, 20);

    private final InMemoryTaskRepository repository = new InMemoryTaskRepository();
    private final ListTasksHandler handler = new ListTasksHandler(repository);

    @Test
    void filtersByProjectId() {
        repository.save(Task.create("A", null, TaskPriority.MEDIUM, null, "proj-1", null, UUID.randomUUID(), CLOCK));
        repository.save(Task.create("B", null, TaskPriority.MEDIUM, null, "proj-2", null, UUID.randomUUID(), CLOCK));

        List<Task> result = handler.handle(new ListTasksQuery("proj-1", null, null, FIRST_PAGE));

        assertEquals(1, result.size());
        assertEquals("A", result.getFirst().getTitle());
    }

    @Test
    void filtersByStatusAndAssignee() {
        UUID assignee = UUID.randomUUID();

        Task assigned = Task.create("A", null, TaskPriority.MEDIUM, null, "proj-1", assignee, UUID.randomUUID(), CLOCK);
        Task other = Task.create("B", null, TaskPriority.MEDIUM, null, "proj-1", null, UUID.randomUUID(), CLOCK);

        assigned.changeStatus(TaskStatus.IN_PROGRESS);

        repository.save(assigned);
        repository.save(other);

        List<Task> result = handler.handle(new ListTasksQuery(null, TaskStatus.IN_PROGRESS, assignee, FIRST_PAGE));

        assertEquals(1, result.size());
        assertEquals("A", result.getFirst().getTitle());
    }

    @Test
    void emptyWhenNoMatch() {
        List<Task> result = handler.handle(new ListTasksQuery("nonexistent", TaskStatus.DONE, null, FIRST_PAGE));

        assertTrue(result.isEmpty());
    }

    @Test
    void appliesPagination() {
        repository.save(Task.create("A", null, TaskPriority.MEDIUM, null, "proj-1", null, UUID.randomUUID(), CLOCK));
        repository.save(Task.create("B", null, TaskPriority.MEDIUM, null, "proj-1", null, UUID.randomUUID(), CLOCK));
        repository.save(Task.create("C", null, TaskPriority.MEDIUM, null, "proj-1", null, UUID.randomUUID(), CLOCK));

        assertEquals(2, handler.handle(new ListTasksQuery("proj-1", null, null, PageRequest.of(0, 2))).size());
        assertEquals(1, handler.handle(new ListTasksQuery("proj-1", null, null, PageRequest.of(1, 2))).size());
    }
}