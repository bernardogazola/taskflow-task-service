package br.pucpr.taskflow.task.domain.exception;

/**
 * Exceção-base para erros de negócio do domínio de tarefas.
 *
 * <p>A hierarquia é selada para deixar explícitas todas as falhas de domínio tratadas
 * pela aplicação. Como esta classe pertence ao domínio, ela não conhece HTTP, DTOs
 * ou detalhes de framework.</p>
 */
public abstract sealed class DomainException extends RuntimeException
        permits ProjectNotFound, TaskNotFound, InvalidStatusTransition {

    protected DomainException(String message) {
        super(message);
    }
}