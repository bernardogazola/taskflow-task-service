package br.pucpr.taskflow.task.domain.model;

import br.pucpr.taskflow.task.domain.event.DomainEvent;
import br.pucpr.taskflow.task.domain.event.TaskAssigned;
import br.pucpr.taskflow.task.domain.event.TaskCreated;
import br.pucpr.taskflow.task.domain.exception.InvalidStatusTransition;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Entidade de domínio que representa uma tarefa.
 *
 * <p>A tarefa pertence a um projeto, pode ter um responsável e registra eventos de
 * domínio quando é criada ou atribuída. Os identificadores de usuário são referências
 * externas e não são validados de forma síncrona contra o User Service.</p>
 */
public final class Task {

    private final String id;
    private String title;
    private String description;
    private TaskStatus status;
    private TaskPriority priority;
    private LocalDate dueDate;
    private UUID assigneeId;
    private final String projectId;
    private final UUID creatorId;
    private final Instant createdAt;
    private final List<DomainEvent> events = new ArrayList<>();

    public Task(String id,
                String title,
                String description,
                TaskStatus status,
                TaskPriority priority,
                LocalDate dueDate,
                UUID assigneeId,
                String projectId,
                UUID creatorId,
                Instant createdAt) {
        this.id = requireText(id, "id");
        this.title = requireText(title, "title");
        this.description = normalizeOptionalText(description, "description");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.priority = Objects.requireNonNull(priority, "priority must not be null");
        this.dueDate = dueDate;
        this.assigneeId = assigneeId;
        this.projectId = requireText(projectId, "projectId");
        this.creatorId = Objects.requireNonNull(creatorId, "creatorId must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    /**
     * Cria uma nova tarefa.
     *
     * <p>A tarefa nasce com status {@link TaskStatus#PENDING}. Quando a prioridade não
     * é informada, assume {@link TaskPriority#MEDIUM}. A criação registra apenas o evento
     * {@link TaskCreated}; atribuições posteriores são representadas por {@link TaskAssigned}.</p>
     *
     * @param title título da tarefa.
     * @param description descrição da tarefa; pode ser {@code null}.
     * @param priority prioridade da tarefa; quando {@code null}, usa {@link TaskPriority#MEDIUM}.
     * @param dueDate prazo da tarefa; pode ser {@code null}.
     * @param projectId projeto ao qual a tarefa pertence.
     * @param assigneeId responsável inicial; pode ser {@code null}.
     * @param creatorId usuário que criou a tarefa.
     * @param clock relógio usado para registrar criação e evento.
     * @return tarefa pronta para persistência.
     */
    public static Task create(String title,
                              String description,
                              TaskPriority priority,
                              LocalDate dueDate,
                              String projectId,
                              UUID assigneeId,
                              UUID creatorId,
                              Clock clock) {
        Objects.requireNonNull(clock, "clock must not be null");

        TaskPriority effectivePriority = priority != null ? priority : TaskPriority.MEDIUM;
        Instant createdAt = Instant.now(clock);

        Task task = new Task(
                UUID.randomUUID().toString(),
                title,
                description,
                TaskStatus.PENDING,
                effectivePriority,
                dueDate,
                assigneeId,
                projectId,
                creatorId,
                createdAt
        );

        task.events.add(new TaskCreated(
                UUID.randomUUID(),
                createdAt,
                task.id,
                task.title,
                task.projectId,
                task.creatorId,
                task.assigneeId
        ));

        return task;
    }

    /**
     * Atribui ou reatribui a tarefa a um responsável.
     *
     * <p>Quando o responsável informado é o mesmo já definido, a operação não altera o
     * agregado e não registra novo evento.</p>
     *
     * @param assigneeId novo responsável.
     * @param assignedBy usuário que realizou a atribuição.
     * @param clock relógio usado para registrar o evento.
     */
    public void assign(UUID assigneeId, UUID assignedBy, Clock clock) {
        Objects.requireNonNull(assigneeId, "assigneeId must not be null");
        Objects.requireNonNull(assignedBy, "assignedBy must not be null");
        Objects.requireNonNull(clock, "clock must not be null");

        if (assigneeId.equals(this.assigneeId)) {
            return;
        }

        this.assigneeId = assigneeId;
        this.events.add(TaskAssigned.of(this.id, this.title, assigneeId, assignedBy, clock));
    }

    /**
     * Altera o status da tarefa.
     *
     * <p>A tarefa permite as transições {@code PENDING -> IN_PROGRESS},
     * {@code PENDING -> DONE}, {@code IN_PROGRESS -> DONE} e
     * {@code IN_PROGRESS -> PENDING}. O status {@code DONE} é terminal.</p>
     *
     * @param newStatus novo status.
     * @throws InvalidStatusTransition quando a transição não é permitida.
     */
    public void changeStatus(TaskStatus newStatus) {
        Objects.requireNonNull(newStatus, "newStatus must not be null");

        if (newStatus == this.status) {
            return;
        }

        if (!isTransitionAllowed(this.status, newStatus)) {
            throw new InvalidStatusTransition(this.status, newStatus);
        }

        this.status = newStatus;
    }

    /**
     * Atualiza os campos de conteúdo da tarefa.
     *
     * <p>Campos nulos são ignorados. Status e responsável são alterados por métodos
     * próprios, para manter suas regras explícitas.</p>
     */
    public void update(String title, String description, TaskPriority priority, LocalDate dueDate) {
        if (title != null) {
            this.title = requireText(title, "title");
        }
        if (description != null) {
            this.description = normalizeOptionalText(description, "description");
        }
        if (priority != null) {
            this.priority = priority;
        }
        if (dueDate != null) {
            this.dueDate = dueDate;
        }
    }

    /**
     * Devolve os eventos pendentes e limpa a lista interna.
     *
     * @return eventos ainda não publicados.
     */
    public List<DomainEvent> pullDomainEvents() {
        List<DomainEvent> pending = new ArrayList<>(events);
        events.clear();
        return pending;
    }

    private static boolean isTransitionAllowed(TaskStatus from, TaskStatus to) {
        return switch (from) {
            case PENDING -> to == TaskStatus.IN_PROGRESS || to == TaskStatus.DONE;
            case IN_PROGRESS -> to == TaskStatus.DONE || to == TaskStatus.PENDING;
            case DONE -> false;
        };
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public UUID getAssigneeId() {
        return assigneeId;
    }

    public String getProjectId() {
        return projectId;
    }

    public UUID getCreatorId() {
        return creatorId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Task other)) {
            return false;
        }
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }

    private static String normalizeOptionalText(String value, String fieldName) {
        if (value == null) {
            return null;
        }
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}