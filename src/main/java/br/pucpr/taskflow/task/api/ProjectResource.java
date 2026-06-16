package br.pucpr.taskflow.task.api;

import br.pucpr.taskflow.task.api.dto.CreateProjectRequest;
import br.pucpr.taskflow.task.api.dto.ProjectResponse;
import br.pucpr.taskflow.task.api.dto.UpdateProjectRequest;
import br.pucpr.taskflow.task.api.error.ErrorResponse;
import br.pucpr.taskflow.task.api.security.Caller;
import br.pucpr.taskflow.task.application.features.createproject.CreateProjectCommand;
import br.pucpr.taskflow.task.application.features.createproject.CreateProjectHandler;
import br.pucpr.taskflow.task.application.features.deleteproject.DeleteProjectCommand;
import br.pucpr.taskflow.task.application.features.deleteproject.DeleteProjectHandler;
import br.pucpr.taskflow.task.application.features.getproject.GetProjectHandler;
import br.pucpr.taskflow.task.application.features.getproject.GetProjectQuery;
import br.pucpr.taskflow.task.application.features.listprojects.ListProjectsHandler;
import br.pucpr.taskflow.task.application.features.listprojects.ListProjectsQuery;
import br.pucpr.taskflow.task.application.features.updateproject.UpdateProjectCommand;
import br.pucpr.taskflow.task.application.features.updateproject.UpdateProjectHandler;
import br.pucpr.taskflow.task.domain.model.Project;
import br.pucpr.taskflow.task.domain.model.ProjectStatus;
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
 * Endpoints de projetos.
 *
 * <p>Todos exigem autenticação. A criação é restrita a usuários com papel de gerente
 * ou administrador. O dono do projeto vem do JWT, não do corpo da requisição.</p>
 */
@Path("/projects")
@Authenticated
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Projetos", description = "Gestão de projetos.")
@SecurityRequirement(name = "bearerAuth")
@APIResponse(
        responseCode = "401",
        description = "Token ausente, inválido ou expirado.",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class))
)
public class ProjectResource {

    private final CreateProjectHandler createProjectHandler;
    private final ListProjectsHandler listProjectsHandler;
    private final GetProjectHandler getProjectHandler;
    private final UpdateProjectHandler updateProjectHandler;
    private final DeleteProjectHandler deleteProjectHandler;

    private final JsonWebToken jwt;

    @Inject
    public ProjectResource(CreateProjectHandler createProjectHandler,
                           ListProjectsHandler listProjectsHandler,
                           GetProjectHandler getProjectHandler,
                           UpdateProjectHandler updateProjectHandler,
                           DeleteProjectHandler deleteProjectHandler,
                           JsonWebToken jwt) {
        this.createProjectHandler = Objects.requireNonNull(createProjectHandler, "createProjectHandler must not be null");
        this.listProjectsHandler = Objects.requireNonNull(listProjectsHandler, "listProjectsHandler must not be null");
        this.getProjectHandler = Objects.requireNonNull(getProjectHandler, "getProjectHandler must not be null");
        this.updateProjectHandler = Objects.requireNonNull(updateProjectHandler, "updateProjectHandler must not be null");
        this.deleteProjectHandler = Objects.requireNonNull(deleteProjectHandler, "deleteProjectHandler must not be null");
        this.jwt = jwt;
    }

    @POST
    @Operation(
            operationId = "createProject",
            summary = "Cria um novo projeto",
            description = "Cria um projeto pertencente ao usuário autenticado. Requer papel MANAGER ou ADMIN."
    )
    @APIResponse(
            responseCode = "201",
            description = "Projeto criado.",
            content = @Content(schema = @Schema(implementation = ProjectResponse.class))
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
    public Response createProject(@Valid CreateProjectRequest request) {
        Caller caller = Caller.from(jwt);
        caller.requireManagerOrAdmin();

        Project project = createProjectHandler.handle(
                new CreateProjectCommand(request.name(), request.description(), caller.id())
        );

        return Response.created(URI.create("/projects/" + project.getId()))
                .entity(ProjectResponse.from(project))
                .build();
    }

    @GET
    @Operation(
            operationId = "listProjects",
            summary = "Lista projetos",
            description = "Lista projetos com filtros opcionais e paginação."
    )
    @APIResponse(
            responseCode = "200",
            description = "Projetos encontrados.",
            content = @Content(schema = @Schema(
                    type = SchemaType.ARRAY,
                    implementation = ProjectResponse.class)
            )
    )
    @APIResponse(
            responseCode = "400",
            description = "Parâmetros inválidos.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    public List<ProjectResponse> listProjects(
            @Parameter(description = "Filtra pelo dono do projeto.", example = "11111111-1111-1111-1111-111111111111")
            @QueryParam("ownerId")
            UUID ownerId,

            @Parameter(description = "Filtra pelo status do projeto.", example = "ACTIVE")
            @QueryParam("status")
            ProjectStatus status,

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

        return listProjectsHandler.handle(new ListProjectsQuery(ownerId, status, pageRequest))
                .stream()
                .map(ProjectResponse::from)
                .toList();
    }

    @GET
    @Path("/{id}")
    @Operation(
            operationId = "getProject",
            summary = "Busca um projeto por id"
    )
    @APIResponse(
            responseCode = "200",
            description = "Projeto encontrado.",
            content = @Content(schema = @Schema(implementation = ProjectResponse.class))
    )
    @APIResponse(
            responseCode = "404",
            description = "Projeto não encontrado.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    public ProjectResponse getProject(@PathParam("id") String id) {
        return ProjectResponse.from(
                getProjectHandler.handle(new GetProjectQuery(id))
        );
    }

    @PUT
    @Path("/{id}")
    @Operation(
            operationId = "updateProject",
            summary = "Atualiza um projeto",
            description = "Atualização parcial: campos nulos mantêm o valor atual."
    )
    @APIResponse(
            responseCode = "200",
            description = "Projeto atualizado.",
            content = @Content(schema = @Schema(implementation = ProjectResponse.class))
    )
    @APIResponse(
            responseCode = "400",
            description = "Dados inválidos.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @APIResponse(
            responseCode = "404",
            description = "Projeto não encontrado.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    public ProjectResponse updateProject(@PathParam("id") String id,
                                         @Valid UpdateProjectRequest request) {
        return ProjectResponse.from(
                updateProjectHandler.handle(
                        new UpdateProjectCommand(id, request.name(), request.description(), request.status())
                )
        );
    }

    @DELETE
    @Path("/{id}")
    @Operation(
            operationId = "deleteProject",
            summary = "Remove um projeto"
    )
    @APIResponse(responseCode = "204", description = "Projeto removido.")
    @APIResponse(
            responseCode = "404",
            description = "Projeto não encontrado.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    public Response deleteProject(@PathParam("id") String id) {
        deleteProjectHandler.handle(new DeleteProjectCommand(id));

        return Response.noContent().build();
    }
}