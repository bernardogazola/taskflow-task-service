package br.pucpr.taskflow.task.domain.model;

/**
 * Situação de um projeto no TaskFlow.
 */
public enum ProjectStatus {

    /**
     * Projeto ativo e em andamento.
     */
    ACTIVE,

    /**
     * Projeto arquivado.
     */
    ARCHIVED,

    /**
     * Projeto concluído.
     */
    COMPLETED
}