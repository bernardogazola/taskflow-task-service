package br.pucpr.taskflow.task.infrastructure.config;

import br.pucpr.taskflow.task.domain.model.Project;
import br.pucpr.taskflow.task.domain.model.Task;
import br.pucpr.taskflow.task.domain.model.TaskPriority;
import br.pucpr.taskflow.task.domain.model.TaskStatus;
import br.pucpr.taskflow.task.domain.pagination.PageRequest;
import br.pucpr.taskflow.task.domain.port.ProjectRepository;
import br.pucpr.taskflow.task.domain.port.TaskRepository;
import io.quarkus.arc.profile.IfBuildProfile;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;
import org.jboss.logging.Logger;

/**
 * Semeia dados de demonstração no perfil de desenvolvimento.
 *
 * <p>Cria um projeto e algumas tarefas para facilitar a validação manual da API no
 * Swagger. Os identificadores de usuário são apenas referências externas; o Task Service
 * não consulta o User Service para validá-los.</p>
 *
 * <p>A semeadura grava diretamente pelos repositórios e não publica eventos no Service Bus.
 * Os eventos acumulados pelas entidades não são recolhidos nem enviados.</p>
 */
@ApplicationScoped
@IfBuildProfile("dev")
public class DevDataSeeder {

    public static final UUID SEED_OWNER_ID =
            UUID.fromString("11111111-1111-1111-1111-111111111111");

    public static final UUID SEED_ASSIGNEE_ID =
            UUID.fromString("22222222-2222-2222-2222-222222222222");

    private static final Logger LOG = Logger.getLogger(DevDataSeeder.class);
    private static final PageRequest FIRST_PAGE = PageRequest.of(0, 1);

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final Clock clock;

    @Inject
    public DevDataSeeder(ProjectRepository projectRepository,
                         TaskRepository taskRepository,
                         Clock clock) {
        this.projectRepository = Objects.requireNonNull(projectRepository, "projectRepository must not be null");
        this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    void onStart(@Observes StartupEvent event) {
        if (!projectRepository.search(SEED_OWNER_ID, null, FIRST_PAGE).isEmpty()) {
            return;
        }

        Project project = projectRepository.save(Project.create(
                "Projeto Demo",
                "Projeto de demonstração do ambiente de desenvolvimento.",
                SEED_OWNER_ID,
                clock
        ));

        seedTask(
                "Configurar ambiente",
                "Subir Mongo e o emulador do Service Bus.",
                TaskPriority.HIGH,
                null,
                null,
                project.getId(),
                SEED_ASSIGNEE_ID
        );

        seedTask(
                "Revisar contratos",
                "Conferir os DTOs da API.",
                TaskPriority.MEDIUM,
                TaskStatus.IN_PROGRESS,
                LocalDate.now(clock).plusDays(7),
                project.getId(),
                SEED_ASSIGNEE_ID
        );

        seedTask(
                "Escrever README",
                "Rascunhar as seções principais em pt-BR.",
                TaskPriority.LOW,
                null,
                null,
                project.getId(),
                null
        );

        LOG.infof("Dev data seeded: projectId=%s ownerId=%s", project.getId(), SEED_OWNER_ID);
    }

    private void seedTask(String title,
                          String description,
                          TaskPriority priority,
                          TaskStatus status,
                          LocalDate dueDate,
                          String projectId,
                          UUID assigneeId) {
        Task task = Task.create(
                title,
                description,
                priority,
                dueDate,
                projectId,
                assigneeId,
                SEED_OWNER_ID,
                clock
        );

        if (status != null) {
            task.changeStatus(status);
        }

        taskRepository.save(task);
    }
}