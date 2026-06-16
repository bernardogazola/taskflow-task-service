package br.pucpr.taskflow.task.infrastructure.persistence;

import io.quarkus.mongodb.panache.common.MongoEntity;
import java.time.Instant;
import org.bson.codecs.pojo.annotations.BsonId;

/**
 * Documento MongoDB da coleção de projetos.
 *
 * <p>Este modelo pertence à infraestrutura e é convertido para a entidade de domínio
 * por {@link ProjectMapper}. Identificadores externos e enums são persistidos como texto
 * para manter o documento simples e portável.</p>
 */
@MongoEntity(collection = "projects")
public class ProjectDocument {

    @BsonId
    public String id;

    public String name;
    public String description;
    public String ownerId;
    public String status;
    public Instant createdAt;

    public ProjectDocument() {}
}