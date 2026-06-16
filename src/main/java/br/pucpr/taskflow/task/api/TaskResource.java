package br.pucpr.taskflow.task.api;

import br.pucpr.taskflow.task.api.dto.AssignTaskRequest;
import br.pucpr.taskflow.task.api.dto.ChangeStatusRequest;
import br.pucpr.taskflow.task.api.dto.CreateTaskRequest;
import br.pucpr.taskflow.task.api.dto.TaskResponse;
import br.pucpr.taskflow.task.api.dto.UpdateTaskRequest;
import br.pucpr.taskflow.task.api.error.ErrorResponse;
import br.pucpr.taskflow.task.api.security.Caller;
import br.pucpr.taskflow.task.application.features.assigntask.AssignTaskCommand;
import br.pucpr.taskflow.task.application.features.assigntask.AssignTaskHandler;
import br.pucpr.taskflow.task.application.features.changetaskstatus.ChangeTaskStatusCommand;
import br.pucpr.taskflow.task.application.features.changetaskstatus.ChangeTaskStatusHandler;
import br.pucpr.taskflow.task.application.features.createtask.CreateTaskCommand;
import br.pucpr.taskflow.task.application.features.createtask.CreateTaskHandler;
import br.pucpr.taskflow.task.application.features.deletetask.DeleteTaskCommand;
import br.pucpr.taskflow.task.application.features.deletetask.DeleteTaskHandler;
import br.pucpr.taskflow.task.application.features.gettask.GetTaskHandler;
import br.pucpr.taskflow.task.application.features.gettask.GetTaskQuery;
import br.pucpr.taskflow.task.application.features.listtasks.ListTasksHandler;
import br.pucpr.taskflow.task.application.features.listtasks.ListTasksQuery;
import br.pucpr.taskflow.task.application.features.updatetask.UpdateTaskCommand;
import br.pucpr.taskflow.task.application.features.updatetask.UpdateTaskHandler;
import br.pucpr.taskflow.task.domain.model.Task;
import br.pucpr.taskflow.task.domain.model.TaskStatus;
import br.pucpr.taskflow.task.domain.pagination.PageRequest;
import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Endpoints de tarefas.
 *
 * <p>Todos exigem autenticação. Criar e atribuir tarefas exigem papel de gerente
 * ou administrador. O criador e o autor da atribuição vêm do JWT, não do corpo da requisição.</p>
 */
@Path("/tasks")
@Authenticated
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Tarefas", description = "Gestão de tarefas.")
@SecurityRequirement(name = "bearerAuth")
@APIResponse(
        responseCode = "401",
        description = "Token ausente, inválido ou expirado.",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class))
)
public class TaskResource {

    private final CreateTaskHandler createTaskHandler;
    private final ListTasksHandler listTasksHandler;
    private final GetTaskHandler getTaskHandler;
    private final UpdateTaskHandler updateTaskHandler;
    private final AssignTaskHandler assignTaskHandler;
    private final ChangeTaskStatusHandler changeTaskStatusHandler;
    private final DeleteTaskHandler deleteTaskHandler;

    private final JsonWebToken jwt;

    @Inject
    public TaskResource(CreateTaskHandler createTaskHandler,
                        ListTasksHandler listTasksHandler,
                        GetTaskHandler getTaskHandler,
                        UpdateTaskHandler updateTaskHandler,
                        AssignTaskHandler assignTaskHandler,
                        ChangeTaskStatusHandler changeTaskStatusHandler,
                        DeleteTaskHandler deleteTaskHandler,
                        JsonWebToken jwt) {
        this.createTaskHandler = Objects.requireNonNull(createTaskHandler, "createTaskHandler must not be null");
        this.listTasksHandler = Objects.requireNonNull(listTasksHandler, "listTasksHandler must not be null");
        this.getTaskHandler = Objects.requireNonNull(getTaskHandler, "getTaskHandler must not be null");
        this.updateTaskHandler = Objects.requireNonNull(updateTaskHandler, "updateTaskHandler must not be null");
        this.assignTaskHandler = Objects.requireNonNull(assignTaskHandler, "assignTaskHandler must not be null");
        this.changeTaskStatusHandler =
                Objects.requireNonNull(changeTaskStatusHandler, "changeTaskStatusHandler must not be null");
        this.deleteTaskHandler = Objects.requireNonNull(deleteTaskHandler, "deleteTaskHandler must not be null");
        this.jwt = jwt;
    }

    @POST
    @Operation(
            operationId = "createTask",
            summary = "Cria uma nova tarefa",
            description = "Cria uma tarefa e publica o evento TaskCreated. Requer papel MANAGER ou ADMIN."
    )
    @APIResponse(
            responseCode = "201",
            description = "Tarefa criada.",
            content = @Content(schema = @Schema(implementation = TaskResponse.class))
    )
    @APIResponse(
            responseCode = "400",
            description = "Dados inválidos.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @APIResponse(
            responseCode = "403",
            description = "Acesso negado.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @APIResponse(
            responseCode = "404",
            description = "Projeto não encontrado.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    public Response createTask(@Valid CreateTaskRequest request) {
        Caller caller = Caller.from(jwt);
        caller.requireManagerOrAdmin();

        Task task = createTaskHandler.handle(new CreateTaskCommand(
                request.title(),
                request.description(),
                request.priority(),
                request.dueDate(),
                request.projectId(),
                request.assigneeId(),
                caller.id()
        ));

        return Response.created(URI.create("/tasks/" + task.getId()))
                .entity(TaskResponse.from(task))
                .build();
    }

    @GET
    @Operation(
            operationId = "listTasks",
            summary = "Lista tarefas",
            description = "Lista tarefas com filtros opcionais e paginação."
    )
    @APIResponse(
            responseCode = "200",
            description = "Tarefas encontradas.",
            content = @Content(schema = @Schema(
                    type = SchemaType.ARRAY,
                    implementation = TaskResponse.class)
            )
    )
    @APIResponse(
            responseCode = "400",
            description = "Parâmetros inválidos.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    public List<TaskResponse> listTasks(
            @Parameter(description = "Filtra pelo projeto.", example = "8b9b6b85-83e4-4d4c-bdb5-89df8de3a021")
            @QueryParam("projectId")
            String projectId,

            @Parameter(description = "Filtra pelo status da tarefa.", example = "PENDING")
            @QueryParam("status")
            TaskStatus status,

            @Parameter(description = "Filtra pelo responsável.", example = "22222222-2222-2222-2222-222222222222")
            @QueryParam("assigneeId")
            UUID assigneeId,

            @Parameter(description = "Página desejada, começando em zero.", example = "0")
            @QueryParam("page")
            @DefaultValue("0")
            @Min(0)
            int page,

            @Parameter(description = "Quantidade de itens por página. Valor máximo: 100.", example = "20")
            @QueryParam("size")
            @DefaultValue("20")
            @Min(1)
            @Max(100)
            int size) {
        PageRequest pageRequest = PageRequest.of(page, size);

        return listTasksHandler.handle(new ListTasksQuery(projectId, status, assigneeId, pageRequest))
                .stream()
                .map(TaskResponse::from)
                .toList();
    }

    @GET
    @Path("/{id}")
    @Operation(
            operationId = "getTask",
            summary = "Busca uma tarefa por id"
    )
    @APIResponse(
            responseCode = "200",
            description = "Tarefa encontrada.",
            content = @Content(schema = @Schema(implementation = TaskResponse.class))
    )
    @APIResponse(
            responseCode = "404",
            description = "Tarefa não encontrada.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    public TaskResponse getTask(@PathParam("id") String id) {
        return TaskResponse.from(
                getTaskHandler.handle(new GetTaskQuery(id))
        );
    }

    @PUT
    @Path("/{id}")
    @Operation(
            operationId = "updateTask",
            summary = "Atualiza uma tarefa",
            description = "Atualização parcial de conteúdo: campos nulos mantêm o valor atual."
    )
    @APIResponse(
            responseCode = "200",
            description = "Tarefa atualizada.",
            content = @Content(schema = @Schema(implementation = TaskResponse.class))
    )
    @APIResponse(
            responseCode = "400",
            description = "Dados inválidos.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @APIResponse(
            responseCode = "404",
            description = "Tarefa não encontrada.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    public TaskResponse updateTask(@PathParam("id") String id,
                                   @Valid UpdateTaskRequest request) {
        return TaskResponse.from(
                updateTaskHandler.handle(new UpdateTaskCommand(
                        id,
                        request.title(),
                        request.description(),
                        request.priority(),
                        request.dueDate()
                ))
        );
    }

    @PATCH
    @Path("/{id}/assignee")
    @Operation(
            operationId = "assignTask",
            summary = "Atribui uma tarefa a um responsável",
            description = "Define o responsável e publica TaskAssigned. Requer papel MANAGER ou ADMIN."
    )
    @APIResponse(
            responseCode = "200",
            description = "Tarefa atribuída.",
            content = @Content(schema = @Schema(implementation = TaskResponse.class))
    )
    @APIResponse(
            responseCode = "400",
            description = "Dados inválidos.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @APIResponse(
            responseCode = "403",
            description = "Acesso negado.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @APIResponse(
            responseCode = "404",
            description = "Tarefa não encontrada.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    public TaskResponse assignTask(@PathParam("id") String id,
                                   @Valid AssignTaskRequest request) {
        Caller caller = Caller.from(jwt);
        caller.requireManagerOrAdmin();

        return TaskResponse.from(
                assignTaskHandler.handle(new AssignTaskCommand(id, request.assigneeId(), caller.id()))
        );
    }

    @PATCH
    @Path("/{id}/status")
    @Operation(
            operationId = "changeTaskStatus",
            summary = "Altera o status de uma tarefa",
            description = "Aplica a transição de status. Uma transição inválida retorna 409."
    )
    @APIResponse(
            responseCode = "200",
            description = "Status alterado.",
            content = @Content(schema = @Schema(implementation = TaskResponse.class))
    )
    @APIResponse(
            responseCode = "400",
            description = "Dados inválidos.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @APIResponse(
            responseCode = "404",
            description = "Tarefa não encontrada.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @APIResponse(
            responseCode = "409",
            description = "Transição de status inválida.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    public TaskResponse changeTaskStatus(@PathParam("id") String id,
                                         @Valid ChangeStatusRequest request) {
        return TaskResponse.from(
                changeTaskStatusHandler.handle(new ChangeTaskStatusCommand(id, request.status()))
        );
    }

    @DELETE
    @Path("/{id}")
    @Operation(
            operationId = "deleteTask",
            summary = "Remove uma tarefa"
    )
    @APIResponse(responseCode = "204", description = "Tarefa removida.")
    @APIResponse(
            responseCode = "404",
            description = "Tarefa não encontrada.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    public Response deleteTask(@PathParam("id") String id) {
        deleteTaskHandler.handle(new DeleteTaskCommand(id));

        return Response.noContent().build();
    }
}