package br.pucpr.taskflow.task.application.features.createtask;

import br.pucpr.taskflow.task.domain.event.DomainEvent;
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
 * Cria uma tarefa e publica os eventos gerados pelo domínio.
 *
 * <p>A tarefa é persistida antes da publicação. Se o broker falhar, a tarefa continua
 * criada e a falha é registrada em log.</p>
 */
@ApplicationScoped
public class CreateTaskHandler {

    private static final Logger LOG = Logger.getLogger(CreateTaskHandler.class);

    private final TaskRepository taskRepository;
    private final EventPublisher eventPublisher;
    private final CreateTaskValidator validator;
    private final Clock clock;

    @Inject
    public CreateTaskHandler(TaskRepository taskRepository,
                             EventPublisher eventPublisher,
                             CreateTaskValidator validator,
                             Clock clock) {
        this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository must not be null");
        this.eventPublisher = Objects.requireNonNull(eventPublisher, "eventPublisher must not be null");
        this.validator = Objects.requireNonNull(validator, "validator must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public Task handle(CreateTaskCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        validator.validate(command);

        Task task = Task.create(
                command.title(),
                command.description(),
                command.priority(),
                command.dueDate(),
                command.projectId(),
                command.assigneeId(),
                command.creatorId(),
                clock
        );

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
                    "Event publish failed for task %s; task persisted",
                    task.getId()
            );
        }
    }
}