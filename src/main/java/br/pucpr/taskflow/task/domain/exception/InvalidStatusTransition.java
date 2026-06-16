package br.pucpr.taskflow.task.domain.exception;

import br.pucpr.taskflow.task.domain.model.TaskStatus;
import java.util.Objects;

/**
 * Erro lançado quando uma tarefa tenta mudar para um status não permitido.
 */
public final class InvalidStatusTransition extends DomainException {

    private final TaskStatus from;
    private final TaskStatus to;

    public InvalidStatusTransition(TaskStatus from, TaskStatus to) {
        super("Invalid status transition: " + from + " -> " + to);
        this.from = Objects.requireNonNull(from, "from must not be null");
        this.to = Objects.requireNonNull(to, "to must not be null");
    }

    public TaskStatus getFrom() {
        return from;
    }

    public TaskStatus getTo() {
        return to;
    }
}