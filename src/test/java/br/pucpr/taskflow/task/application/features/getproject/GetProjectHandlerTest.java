package br.pucpr.taskflow.task.application.features.getproject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.pucpr.taskflow.task.domain.exception.ProjectNotFound;
import br.pucpr.taskflow.task.domain.model.Project;
import br.pucpr.taskflow.task.testsupport.InMemoryProjectRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class GetProjectHandlerTest {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-06-01T12:00:00Z"),
            ZoneOffset.UTC
    );

    private final InMemoryProjectRepository repository = new InMemoryProjectRepository();
    private final GetProjectHandler handler = new GetProjectHandler(repository);

    @Test
    void returnsExistingProject() {
        Project saved = repository.save(Project.create("X", null, UUID.randomUUID(), CLOCK));

        Project result = handler.handle(new GetProjectQuery(saved.getId()));

        assertEquals(saved.getId(), result.getId());
    }

    @Test
    void throwsWhenMissing() {
        assertThrows(
                ProjectNotFound.class,
                () -> handler.handle(new GetProjectQuery("missing"))
        );
    }
}