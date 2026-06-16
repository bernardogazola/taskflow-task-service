package br.pucpr.taskflow.task.application.features.createproject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.pucpr.taskflow.task.domain.model.Project;
import br.pucpr.taskflow.task.domain.model.ProjectStatus;
import br.pucpr.taskflow.task.testsupport.InMemoryProjectRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CreateProjectHandlerTest {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-06-01T12:00:00Z"),
            ZoneOffset.UTC
    );

    private final InMemoryProjectRepository repository = new InMemoryProjectRepository();
    private final CreateProjectHandler handler =
            new CreateProjectHandler(repository, new CreateProjectValidator(), CLOCK);

    @Test
    void createsActiveProjectOwnedByCaller() {
        UUID ownerId = UUID.randomUUID();

        Project created = handler.handle(new CreateProjectCommand("Plataforma", "Descrição", ownerId));

        assertEquals("Plataforma", created.getName());
        assertEquals("Descrição", created.getDescription());
        assertEquals(ownerId, created.getOwnerId());
        assertEquals(ProjectStatus.ACTIVE, created.getStatus());
        assertEquals(Instant.parse("2026-06-01T12:00:00Z"), created.getCreatedAt());
        assertTrue(repository.findById(created.getId()).isPresent());
    }

    @Test
    void rejectsBlankName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> handler.handle(new CreateProjectCommand("   ", "x", UUID.randomUUID()))
        );
    }
}