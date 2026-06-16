package br.pucpr.taskflow.task.application.features.deleteproject;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.pucpr.taskflow.task.domain.exception.ProjectNotFound;
import br.pucpr.taskflow.task.domain.model.Project;
import br.pucpr.taskflow.task.testsupport.InMemoryProjectRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DeleteProjectHandlerTest {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-06-01T12:00:00Z"),
            ZoneOffset.UTC
    );

    private final InMemoryProjectRepository repository = new InMemoryProjectRepository();
    private final DeleteProjectHandler handler = new DeleteProjectHandler(repository);

    @Test
    void deletesExisting() {
        Project saved = repository.save(Project.create("X", null, UUID.randomUUID(), CLOCK));

        handler.handle(new DeleteProjectCommand(saved.getId()));

        assertTrue(repository.findById(saved.getId()).isEmpty());
    }

    @Test
    void throwsWhenMissing() {
        assertThrows(
                ProjectNotFound.class,
                () -> handler.handle(new DeleteProjectCommand("missing"))
        );
    }
}