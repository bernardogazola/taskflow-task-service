package br.pucpr.taskflow.task.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.pucpr.taskflow.task.domain.event.DomainEvent;
import br.pucpr.taskflow.task.domain.event.TaskAssigned;
import br.pucpr.taskflow.task.domain.event.TaskCreated;
import br.pucpr.taskflow.task.domain.exception.InvalidStatusTransition;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TaskTest {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-06-01T12:00:00Z"),
            ZoneOffset.UTC
    );

    private static final UUID CREATOR = UUID.randomUUID();
    private static final UUID ASSIGNEE = UUID.randomUUID();

    @Test
    void createSemResponsavelRegistraTaskCreatedComAssigneeNulo() {
        Task task = Task.create(
                "Revisar relatório",
                "desc",
                TaskPriority.HIGH,
                null,
                "proj-1",
                null,
                CREATOR,
                CLOCK
        );

        assertNotNull(task.getId());
        assertEquals(Instant.parse("2026-06-01T12:00:00Z"), task.getCreatedAt());
        assertEquals(TaskStatus.PENDING, task.getStatus());
        assertEquals(TaskPriority.HIGH, task.getPriority());

        List<DomainEvent> events = task.pullDomainEvents();

        assertEquals(1, events.size());
        TaskCreated created = assertInstanceOf(TaskCreated.class, events.get(0));
        assertEquals(task.getId(), created.taskId());
        assertEquals("Revisar relatório", created.title());
        assertEquals("proj-1", created.projectId());
        assertEquals(CREATOR, created.creatorId());
        assertNull(created.assigneeId());
        assertNotNull(created.eventId());
        assertEquals(Instant.parse("2026-06-01T12:00:00Z"), created.occurredAt());
    }

    @Test
    void createComResponsavelRegistraApenasTaskCreatedComAssigneePreenchido() {
        Task task = Task.create(
                "Tarefa",
                "desc",
                null,
                null,
                "proj-1",
                ASSIGNEE,
                CREATOR,
                CLOCK
        );

        assertEquals(TaskPriority.MEDIUM, task.getPriority());
        assertEquals(ASSIGNEE, task.getAssigneeId());

        List<DomainEvent> events = task.pullDomainEvents();

        assertEquals(1, events.size(), "criação publica apenas TaskCreated");
        TaskCreated created = assertInstanceOf(TaskCreated.class, events.get(0));
        assertEquals(ASSIGNEE, created.assigneeId());
    }

    @Test
    void pullDomainEventsLimpaOsEventos() {
        Task task = Task.create("Tarefa", "desc", null, null, "proj-1", ASSIGNEE, CREATOR, CLOCK);

        assertEquals(1, task.pullDomainEvents().size());
        assertTrue(task.pullDomainEvents().isEmpty());
    }

    @Test
    void assignRegistraTaskAssignedComAssignedByInformado() {
        Task task = Task.create("Tarefa", "desc", null, null, "proj-1", null, CREATOR, CLOCK);
        task.pullDomainEvents();

        UUID manager = UUID.randomUUID();

        task.assign(ASSIGNEE, manager, CLOCK);

        assertEquals(ASSIGNEE, task.getAssigneeId());

        List<DomainEvent> events = task.pullDomainEvents();

        assertEquals(1, events.size());
        TaskAssigned assigned = assertInstanceOf(TaskAssigned.class, events.get(0));
        assertEquals(ASSIGNEE, assigned.assigneeId());
        assertEquals(manager, assigned.assignedBy());
        assertEquals(Instant.parse("2026-06-01T12:00:00Z"), assigned.occurredAt());
    }

    @Test
    void assignMesmoResponsavelNaoRegistraNovoEvento() {
        Task task = Task.create("Tarefa", "desc", null, null, "proj-1", ASSIGNEE, CREATOR, CLOCK);
        task.pullDomainEvents();

        task.assign(ASSIGNEE, CREATOR, CLOCK);

        assertTrue(task.pullDomainEvents().isEmpty());
    }

    @Test
    void changeStatusPermiteTransicoesLegais() {
        Task task = Task.create("Tarefa", "desc", null, null, "proj-1", null, CREATOR, CLOCK);

        task.changeStatus(TaskStatus.IN_PROGRESS);
        assertEquals(TaskStatus.IN_PROGRESS, task.getStatus());

        task.changeStatus(TaskStatus.PENDING);
        assertEquals(TaskStatus.PENDING, task.getStatus());

        task.changeStatus(TaskStatus.DONE);
        assertEquals(TaskStatus.DONE, task.getStatus());
    }

    @Test
    void changeStatusParaOMesmoStatusEhNoOp() {
        Task task = Task.create("Tarefa", "desc", null, null, "proj-1", null, CREATOR, CLOCK);

        task.changeStatus(TaskStatus.DONE);
        task.changeStatus(TaskStatus.DONE);

        assertEquals(TaskStatus.DONE, task.getStatus());
    }

    @Test
    void changeStatusRejeitaTransicaoAPartirDeDone() {
        Task task = Task.create("Tarefa", "desc", null, null, "proj-1", null, CREATOR, CLOCK);

        task.changeStatus(TaskStatus.DONE);

        assertThrows(InvalidStatusTransition.class, () -> task.changeStatus(TaskStatus.IN_PROGRESS));
        assertThrows(InvalidStatusTransition.class, () -> task.changeStatus(TaskStatus.PENDING));
    }
}