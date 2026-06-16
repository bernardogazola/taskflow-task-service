package br.pucpr.taskflow.task.api;

import jakarta.ws.rs.core.Application;
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.enums.SecuritySchemeType;
import org.eclipse.microprofile.openapi.annotations.info.Contact;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.info.License;
import org.eclipse.microprofile.openapi.annotations.security.SecurityScheme;

/**
 * Configuração geral da documentação OpenAPI do Task Service.
 *
 * <p>Declara o esquema {@code bearerAuth}, usado pelos recursos protegidos. O token é
 * emitido pelo User Service e validado por este serviço.</p>
 */
@OpenAPIDefinition(
        info = @Info(
                title = "TaskFlow - Task Service",
                version = "1.0.0",
                description = "Microsserviço responsável por projetos, tarefas e publicação "
                        + "de eventos de tarefas no Azure Service Bus.",
                contact = @Contact(
                        name = "Equipe TaskFlow"
                ),
                license = @License(
                        name = "Academic Project"
                )
        )
)
@SecurityScheme(
        securitySchemeName = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Token JWT emitido pelo User Service."
)
public class OpenApiConfig extends Application {
}