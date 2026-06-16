package br.pucpr.taskflow.task.infrastructure.persistence;

import io.quarkus.mongodb.panache.PanacheMongoRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Repositório Panache de baixo nível para {@link TaskDocument}.
 *
 * <p>Fica separado do adaptador da porta de domínio para manter o uso do Panache
 * restrito à infraestrutura.</p>
 */
@ApplicationScoped
class TaskEntityRepository implements PanacheMongoRepositoryBase<TaskDocument, String> {
}