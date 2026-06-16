package br.pucpr.taskflow.task.application.features.listprojects;

import br.pucpr.taskflow.task.domain.model.ProjectStatus;
import br.pucpr.taskflow.task.domain.pagination.PageRequest;
import java.util.Objects;
import java.util.UUID;

/**
 * Consulta de projetos com filtros opcionais.
 *
 * @param ownerId dono do projeto; pode ser {@code null}.
 * @param status status do projeto; pode ser {@code null}.
 * @param pageRequest paginação da consulta.
 */
public record ListProjectsQuery(UUID ownerId, ProjectStatus status, PageRequest pageRequest) {

    public ListProjectsQuery {
        pageRequest = Objects.requireNonNull(pageRequest, "pageRequest must not be null");
    }
}