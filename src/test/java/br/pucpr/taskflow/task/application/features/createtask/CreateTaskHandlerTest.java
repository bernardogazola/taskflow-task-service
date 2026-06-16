package br.pucpr.taskflow.task.application.features.createtask;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.pucpr.taskflow.task.domain.event.DomainEvent;
import br.pucpr.taskflow.task.domain.event.TaskCreated;
import br.pucpr.taskflow.task.domain.exception.ProjectNotFound;
import br.pucpr.taskflow.task.domain.model.Project;
import br.pucpr.taskflow.task.domain.model.Task;
import br.pucpr.taskflow.task.domain.model.TaskPriority;
import br.pucpr.taskflow.task.testsupport.InMemoryProjectRepository;
import br.pucpr.taskflow.task.testsupport.InMemoryTaskRepository;
import br.pucpr.taskflow.task.testsupport.RecordingEventPublisher;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CreateTaskHandlerTest {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-06-01T12:00:00Z"),
            ZoneOffset.UTC
    );

    private final InMemoryProjectRepository projects = new InMemoryProjectRepository();
    private final InMemoryTaskRepository tasks = new InMemoryTaskRepository();
    private final RecordingEventPublisher publisher = new RecordingEventPublisher();
    private final CreateTaskHandler handler = new CreateTaskHandler(
            tasks,
            publisher,
            new CreateTaskValidator(projects),
            CLOCK
    );

    @Test
    void createsTaskWithoutAssigneePublishesOnlyTaskCreated() {
        Project project = seedProject();
        UUID creator = UUID.randomUUID();

        Task created = handler.handle(new CreateTaskCommand(
                "Planejar sprint",
                "Descrição",
                TaskPriority.HIGH,
                LocalDate.now(CLOCK).plusDays(3),
                project.getId(),
                null,
                creator
        ));

        assertTrue(tasks.findById(created.getId()).isPresent());

        List<DomainEvent> events = publisher.published();

        assertEquals(1, events.size());
        TaskCreated event = assertInstanceOf(TaskCreated.class, events.get(0));
        assertEquals(created.getId(), event.taskId());
        assertEquals("Planejar sprint", event.title());
        assertEquals(project.getId(), event.projectId());
        assertEquals(creator, event.creatorId());
        assertNull(event.assigneeId());
    }

    @Test
    void createsTaskWithAssigneePublishesOnlyTaskCreatedWithAssignee() {
        Project project = seedProject();
        UUID creator = UUID.randomUUID();
        UUID assignee = UUID.randomUUID();

        Task created = handler.handle(new CreateTaskCommand(
                "Revisar contrato",
                null,
                null,
                null,
                project.getId(),
                assignee,
                creator
        ));

        List<DomainEvent> events = publisher.published();

        assertEquals(1, events.size(), "criação publica apenas TaskCreated");
        TaskCreated createdEvent = assertInstanceOf(TaskCreated.class, events.get(0));
        assertEquals(created.getId(), createdEvent.taskId());
        assertEquals(assignee, createdEvent.assigneeId());
    }

    @Test
    void publishFailureDoesNotFailTheCreate() {
        Project project = seedProject();
        publisher.failWith(new RuntimeException("broker down"));

        Task created = handler.handle(new CreateTaskCommand(
                "Resiliente",
                null,
                null,
                null,
                project.getId(),
                UUID.randomUUID(),
                UUID.randomUUID()
        ));

        assertTrue(tasks.findById(created.getId()).isPresent());
    }

    @Test
    void rejectsMissingProject() {
        assertThrows(
                ProjectNotFound.class,
                () -> handler.handle(new CreateTaskCommand(
                        "Tarefa",
                        null,
                        null,
                        null,
                        "missing-project",
                        null,
                        UUID.randomUUID()
                ))
        );
    }

    @Test
    void rejectsBlankTitle() {
        Project project = seedProject();

        assertThrows(
                IllegalArgumentException.class,
                () -> handler.handle(new CreateTaskCommand(
                        "   ",
                        null,
                        null,
                        null,
                        project.getId(),
                        null,
                        UUID.randomUUID()
                ))
        );
    }

    private Project seedProject() {
        return projects.save(Project.create("Projeto", null, UUID.randomUUID(), CLOCK));
    }
}