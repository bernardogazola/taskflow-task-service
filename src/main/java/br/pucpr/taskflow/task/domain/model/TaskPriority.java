package br.pucpr.taskflow.task.domain.model;

/**
 * Prioridade de uma tarefa.
 */
public enum TaskPriority {

    /**
     * Baixa prioridade.
     */
    LOW,

    /**
     * Prioridade padrão quando nenhuma é informada.
     */
    MEDIUM,

    /**
     * Alta prioridade.
     */
    HIGH
}