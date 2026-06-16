package br.pucpr.taskflow.task.infrastructure.messaging;

import java.util.Objects;
import java.util.UUID;

/**
 * Carga do evento de criação de tarefa.
 *
 * <p>A tarefa pode ser criada sem responsável. Nesse caso, {@code assigneeId} é nulo
 * e será serializado dessa forma no JSON.</p>
 *
 * @param taskId identificador da tarefa.
 * @param title título da tarefa.
 * @param projectId projeto ao qual a tarefa pertence.
 * @param creatorId usuário que criou a tarefa.
 * @param assigneeId responsável inicial; pode ser {@code null}.
 */
public record TaskCreatedData(String taskId,
                              String title,
                              String projectId,
                              UUID creatorId,
                              UUID assigneeId) {

    public TaskCreatedData {
        taskId = requireText(taskId, "taskId");
        title = requireText(title, "title");
        projectId = requireText(projectId, "projectId");
        creatorId = Objects.requireNonNull(creatorId, "creatorId must not be null");
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}