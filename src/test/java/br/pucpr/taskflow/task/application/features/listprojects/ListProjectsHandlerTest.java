package br.pucpr.taskflow.task.application.features.listprojects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.pucpr.taskflow.task.domain.model.Project;
import br.pucpr.taskflow.task.domain.model.ProjectStatus;
import br.pucpr.taskflow.task.domain.pagination.PageRequest;
import br.pucpr.taskflow.task.testsupport.InMemoryProjectRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ListProjectsHandlerTest {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-06-01T12:00:00Z"),
            ZoneOffset.UTC
    );

    private static final PageRequest FIRST_PAGE = PageRequest.of(0, 20);

    private final InMemoryProjectRepository repository = new InMemoryProjectRepository();
    private final ListProjectsHandler handler = new ListProjectsHandler(repository);

    @Test
    void filtersByOwnerAndStatus() {
        UUID ownerA = UUID.randomUUID();
        UUID ownerB = UUID.randomUUID();

        repository.save(Project.create("A1", null, ownerA, CLOCK));
        repository.save(Project.create("A2", null, ownerA, CLOCK));
        repository.save(Project.create("B1", null, ownerB, CLOCK));

        assertEquals(2, handler.handle(new ListProjectsQuery(ownerA, null, FIRST_PAGE)).size());
        assertEquals(1, handler.handle(new ListProjectsQuery(ownerB, null, FIRST_PAGE)).size());
        assertEquals(3, handler.handle(new ListProjectsQuery(null, ProjectStatus.ACTIVE, FIRST_PAGE)).size());
        assertEquals(2, handler.handle(new ListProjectsQuery(ownerA, ProjectStatus.ACTIVE, FIRST_PAGE)).size());
        assertTrue(handler.handle(new ListProjectsQuery(ownerA, ProjectStatus.ARCHIVED, FIRST_PAGE)).isEmpty());
        assertEquals(3, handler.handle(new ListProjectsQuery(null, null, FIRST_PAGE)).size());
    }

    @Test
    void appliesPagination() {
        UUID owner = UUID.randomUUID();

        repository.save(Project.create("A1", null, owner, CLOCK));
        repository.save(Project.create("A2", null, owner, CLOCK));
        repository.save(Project.create("A3", null, owner, CLOCK));

        assertEquals(2, handler.handle(new ListProjectsQuery(owner, null, PageRequest.of(0, 2))).size());
        assertEquals(1, handler.handle(new ListProjectsQuery(owner, null, PageRequest.of(1, 2))).size());
    }
}