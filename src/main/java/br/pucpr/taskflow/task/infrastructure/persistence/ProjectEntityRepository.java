package br.pucpr.taskflow.task.infrastructure.persistence;

import io.quarkus.mongodb.panache.PanacheMongoRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Repositório Panache de baixo nível para {@link ProjectDocument}.
 *
 * <p>Fica separado do adaptador da porta de domínio para manter o uso do Panache
 * restrito à infraestrutura.</p>
 */
@ApplicationScoped
class ProjectEntityRepository implements PanacheMongoRepositoryBase<ProjectDocument, String> {
}