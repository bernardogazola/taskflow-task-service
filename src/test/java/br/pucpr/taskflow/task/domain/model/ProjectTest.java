package br.pucpr.taskflow.task.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ProjectTest {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-06-01T12:00:00Z"),
            ZoneOffset.UTC
    );

    @Test
    void createNasceAtivoComIdECreatedAt() {
        UUID owner = UUID.randomUUID();

        Project project = Project.create("Projeto Alpha", "descrição", owner, CLOCK);

        assertNotNull(project.getId());
        assertEquals(Instant.parse("2026-06-01T12:00:00Z"), project.getCreatedAt());
        assertEquals(ProjectStatus.ACTIVE, project.getStatus());
        assertEquals(owner, project.getOwnerId());
        assertEquals("Projeto Alpha", project.getName());
    }

    @Test
    void updateIgnoraCamposNulos() {
        Project project = Project.create("Projeto Alpha", "descrição", UUID.randomUUID(), CLOCK);

        project.update(null, null, ProjectStatus.COMPLETED);

        assertEquals("Projeto Alpha", project.getName());
        assertEquals("descrição", project.getDescription());
        assertEquals(ProjectStatus.COMPLETED, project.getStatus());
    }
}