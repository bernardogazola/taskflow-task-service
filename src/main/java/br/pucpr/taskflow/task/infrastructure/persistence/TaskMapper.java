package br.pucpr.taskflow.task.infrastructure.persistence;

import br.pucpr.taskflow.task.domain.model.Task;
import br.pucpr.taskflow.task.domain.model.TaskPriority;
import br.pucpr.taskflow.task.domain.model.TaskStatus;
import java.util.Objects;
import java.util.UUID;

/**
 * Converte tarefas entre o modelo de domínio e o documento MongoDB.
 */
final class TaskMapper {

    private TaskMapper() {
    }

    static TaskDocument toDocument(Task task) {
        Objects.requireNonNull(task, "task must not be null");

        TaskDocument document = new TaskDocument();
        document.id = task.getId();
        document.title = task.getTitle();
        document.description = task.getDescription();
        document.status = task.getStatus().name();
        document.priority = task.getPriority().name();
        document.dueDate = task.getDueDate();
        document.assigneeId = task.getAssigneeId() == null ? null : task.getAssigneeId().toString();
        document.projectId = task.getProjectId();
        document.creatorId = task.getCreatorId().toString();
        document.createdAt = task.getCreatedAt();

        return document;
    }

    static Task toDomain(TaskDocument document) {
        Objects.requireNonNull(document, "document must not be null");

        return new Task(
                document.id,
                document.title,
                document.description,
                TaskStatus.valueOf(document.status),
                TaskPriority.valueOf(document.priority),
                document.dueDate,
                document.assigneeId == null ? null : UUID.fromString(document.assigneeId),
                document.projectId,
                UUID.fromString(document.creatorId),
                document.createdAt
        );
    }
}