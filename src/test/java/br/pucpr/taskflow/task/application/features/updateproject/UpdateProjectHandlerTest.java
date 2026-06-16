package br.pucpr.taskflow.task.application.features.updateproject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.pucpr.taskflow.task.domain.exception.ProjectNotFound;
import br.pucpr.taskflow.task.domain.model.Project;
import br.pucpr.taskflow.task.domain.model.ProjectStatus;
import br.pucpr.taskflow.task.testsupport.InMemoryProjectRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class UpdateProjectHandlerTest {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-06-01T12:00:00Z"),
            ZoneOffset.UTC
    );

    private final InMemoryProjectRepository repository = new InMemoryProjectRepository();
    private final UpdateProjectHandler handler = new UpdateProjectHandler(repository);

    @Test
    void appliesPartialUpdate() {
        Project saved = repository.save(Project.create("Old", "Desc", UUID.randomUUID(), CLOCK));

        Project updated = handler.handle(
                new UpdateProjectCommand(saved.getId(), "New", null, ProjectStatus.ARCHIVED)
        );

        assertEquals("New", updated.getName());
        assertEquals("Desc", updated.getDescription());
        assertEquals(ProjectStatus.ARCHIVED, updated.getStatus());
    }

    @Test
    void throwsWhenMissing() {
        assertThrows(
                ProjectNotFound.class,
                () -> handler.handle(new UpdateProjectCommand("missing", "x", null, null))
        );
    }
}