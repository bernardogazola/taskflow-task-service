package br.pucpr.taskflow.task.infrastructure.persistence;

import br.pucpr.taskflow.task.domain.model.Project;
import br.pucpr.taskflow.task.domain.model.ProjectStatus;
import java.util.Objects;
import java.util.UUID;

/**
 * Converte projetos entre o modelo de domínio e o documento MongoDB.
 */
final class ProjectMapper {

    private ProjectMapper() {
    }

    static ProjectDocument toDocument(Project project) {
        Objects.requireNonNull(project, "project must not be null");

        ProjectDocument document = new ProjectDocument();
        document.id = project.getId();
        document.name = project.getName();
        document.description = project.getDescription();
        document.ownerId = project.getOwnerId().toString();
        document.status = project.getStatus().name();
        document.createdAt = project.getCreatedAt();

        return document;
    }

    static Project toDomain(ProjectDocument document) {
        Objects.requireNonNull(document, "document must not be null");

        return new Project(
                document.id,
                document.name,
                document.description,
                UUID.fromString(document.ownerId),
                ProjectStatus.valueOf(document.status),
                document.createdAt
        );
    }
}