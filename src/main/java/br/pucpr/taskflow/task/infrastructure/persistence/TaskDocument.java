package br.pucpr.taskflow.task.infrastructure.persistence;

import io.quarkus.mongodb.panache.common.MongoEntity;
import java.time.Instant;
import java.time.LocalDate;
import org.bson.codecs.pojo.annotations.BsonId;

/**
 * Documento MongoDB da coleção de tarefas.
 *
 * <p>Este modelo pertence à infraestrutura e é convertido para a entidade de domínio
 * por {@link TaskMapper}. Identificadores externos e enums são persistidos como texto.</p>
 */
@MongoEntity(collection = "tasks")
public class TaskDocument {

    @BsonId
    public String id;

    public String title;
    public String description;
    public String status;
    public String priority;
    public LocalDate dueDate;
    public String assigneeId;
    public String projectId;
    public String creatorId;
    public Instant createdAt;

    public TaskDocument() {}
}