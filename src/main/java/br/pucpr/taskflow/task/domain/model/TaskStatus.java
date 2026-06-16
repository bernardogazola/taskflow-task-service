package br.pucpr.taskflow.task.domain.model;

/**
 * Situação de uma tarefa no fluxo de trabalho.
 */
public enum TaskStatus {

    /**
     * Tarefa criada, mas ainda não iniciada.
     */
    PENDING,

    /**
     * Tarefa em andamento.
     */
    IN_PROGRESS,

    /**
     * Tarefa concluída.
     */
    DONE
}