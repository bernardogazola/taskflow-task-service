package br.pucpr.taskflow.task.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.pucpr.taskflow.task.domain.model.Project;
import br.pucpr.taskflow.task.domain.model.ProjectStatus;
import br.pucpr.taskflow.task.domain.model.Task;
import br.pucpr.taskflow.task.domain.model.TaskPriority;
import br.pucpr.taskflow.task.domain.model.TaskStatus;
import br.pucpr.taskflow.task.domain.pagination.PageRequest;
import br.pucpr.taskflow.task.domain.port.ProjectRepository;
import br.pucpr.taskflow.task.domain.port.TaskRepository;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

@QuarkusTest
class MongoRepositoryRoundTripTest {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-06-01T12:00:00Z"),
            ZoneOffset.UTC
    );

    private static final PageRequest FIRST_PAGE = PageRequest.of(0, 20);

    @Inject
    ProjectRepository projects;

    @Inject
    TaskRepository tasks;

    @Test
    void projectRoundTrip() {
        UUID ownerId = UUID.randomUUID();

        Project saved = projects.save(Project.create("Plataforma", "Projeto da plataforma", ownerId, CLOCK));

        Optional<Project> found = projects.findById(saved.getId());

        assertTrue(found.isPresent());

        Project project = found.get();

        assertEquals(saved.getId(), project.getId());
        assertEquals("Plataforma", project.getName());
        assertEquals("Projeto da plataforma", project.getDescription());
        assertEquals(ownerId, project.getOwnerId());
        assertEquals(ProjectStatus.ACTIVE, project.getStatus());
        assertEquals(saved.getCreatedAt().toEpochMilli(), project.getCreatedAt().toEpochMilli());

        assertEquals(1, projects.search(ownerId, null, FIRST_PAGE).size());
        assertEquals(1, projects.search(ownerId, ProjectStatus.ACTIVE, FIRST_PAGE).size());

        assertTrue(projects.search(null, ProjectStatus.ACTIVE, FIRST_PAGE)
                .stream()
                .anyMatch(item -> item.getId().equals(saved.getId())));

        assertTrue(projects.search(UUID.randomUUID(), null, FIRST_PAGE).isEmpty());

        assertTrue(projects.deleteById(saved.getId()));
        assertTrue(projects.findById(saved.getId()).isEmpty());
        assertFalse(projects.deleteById(saved.getId()));
    }

    @Test
    void taskRoundTripWithAssigneeAndDueDate() {
        String projectId = UUID.randomUUID().toString();
        UUID creatorId = UUID.randomUUID();
        UUID assigneeId = UUID.randomUUID();
        LocalDate dueDate = LocalDate.now(CLOCK).plusDays(7);

        Task saved = tasks.save(Task.create(
                "Revisar relatório",
                "Revisão trimestral",
                TaskPriority.HIGH,
                dueDate,
                projectId,
                assigneeId,
                creatorId,
                CLOCK
        ));

        Task task = tasks.findById(saved.getId()).orElseThrow();

        assertEquals(saved.getId(), task.getId());
        assertEquals("Revisar relatório", task.getTitle());
        assertEquals("Revisão trimestral", task.getDescription());
        assertEquals(TaskStatus.PENDING, task.getStatus());
        assertEquals(TaskPriority.HIGH, task.getPriority());
        assertEquals(dueDate, task.getDueDate());
        assertEquals(assigneeId, task.getAssigneeId());
        assertEquals(projectId, task.getProjectId());
        assertEquals(creatorId, task.getCreatorId());
        assertEquals(saved.getCreatedAt().toEpochMilli(), task.getCreatedAt().toEpochMilli());

        assertTrue(tasks.search(projectId, null, null, FIRST_PAGE)
                .stream()
                .anyMatch(item -> item.getId().equals(saved.getId())));

        assertTrue(tasks.search(null, TaskStatus.PENDING, assigneeId, FIRST_PAGE)
                .stream()
                .anyMatch(item -> item.getId().equals(saved.getId())));

        assertEquals(1, tasks.search(projectId, TaskStatus.PENDING, assigneeId, FIRST_PAGE).size());
        assertTrue(tasks.search(null, null, UUID.randomUUID(), FIRST_PAGE).isEmpty());

        assertTrue(tasks.deleteById(saved.getId()));
        assertFalse(tasks.deleteById(saved.getId()));
    }

    @Test
    void taskRoundTripWithoutAssigneeOrDueDate() {
        String projectId = UUID.randomUUID().toString();
        UUID creatorId = UUID.randomUUID();

        Task saved = tasks.save(Task.create(
                "Tarefa simples",
                null,
                null,
                null,
                projectId,
                null,
                creatorId,
                CLOCK
        ));

        Task task = tasks.findById(saved.getId()).orElseThrow();

        assertNull(task.getDescription());
        assertNull(task.getDueDate());
        assertNull(task.getAssigneeId());
        assertEquals(TaskPriority.MEDIUM, task.getPriority());
        assertEquals(TaskStatus.PENDING, task.getStatus());
    }
}