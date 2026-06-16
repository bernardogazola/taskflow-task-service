package br.pucpr.taskflow.task.application.features.assigntask;

import br.pucpr.taskflow.task.domain.event.DomainEvent;
import br.pucpr.taskflow.task.domain.exception.TaskNotFound;
import br.pucpr.taskflow.task.domain.model.Task;
import br.pucpr.taskflow.task.domain.port.EventPublisher;
import br.pucpr.taskflow.task.domain.port.TaskRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Clock;
import java.util.List;
import java.util.Objects;
import org.jboss.logging.Logger;

/**
 * Atribui uma tarefa a um responsável.
 *
 * <p>A alteração é persistida antes da publicação do evento. Se a publicação falhar,
 * a atribuição continua válida e a falha é registrada em log.</p>
 */
@ApplicationScoped
public class AssignTaskHandler {

    private static final Logger LOG = Logger.getLogger(AssignTaskHandler.class);

    private final TaskRepository taskRepository;
    private final EventPublisher eventPublisher;
    private final Clock clock;

    @Inject
    public AssignTaskHandler(TaskRepository taskRepository,
                             EventPublisher eventPublisher,
                             Clock clock) {
        this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository must not be null");
        this.eventPublisher = Objects.requireNonNull(eventPublisher, "eventPublisher must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public Task handle(AssignTaskCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        Task task = taskRepository.findById(command.taskId())
                .orElseThrow(() -> new TaskNotFound(command.taskId()));

        task.assign(command.assigneeId(), command.assignedBy(), clock);

        Task saved = taskRepository.save(task);
        publishNonFatal(task);

        return saved;
    }

    private void publishNonFatal(Task task) {
        List<DomainEvent> events = task.pullDomainEvents();

        if (events.isEmpty()) {
            return;
        }

        try {
            events.forEach(eventPublisher::publish);
        } catch (RuntimeException exception) {
            LOG.warnf(
                    exception,
                    "Event publish failed for task %s; assignment persisted",
                    task.getId()
            );
        }
    }
}