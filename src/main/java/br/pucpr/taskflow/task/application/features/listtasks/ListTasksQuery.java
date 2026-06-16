package br.pucpr.taskflow.task.application.features.listtasks;

import br.pucpr.taskflow.task.domain.model.TaskStatus;
import br.pucpr.taskflow.task.domain.pagination.PageRequest;
import java.util.Objects;
import java.util.UUID;

/**
 * Consulta de tarefas com filtros opcionais.
 *
 * @param projectId projeto da tarefa; pode ser {@code null}.
 * @param status status da tarefa; pode ser {@code null}.
 * @param assigneeId responsável pela tarefa; pode ser {@code null}.
 * @param pageRequest paginação da consulta.
 */
public record ListTasksQuery(String projectId,
                             TaskStatus status,
                             UUID assigneeId,
                             PageRequest pageRequest) {

    public ListTasksQuery {
        projectId = normalizeOptionalText(projectId, "projectId");
        pageRequest = Objects.requireNonNull(pageRequest, "pageRequest must not be null");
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