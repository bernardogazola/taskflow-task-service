package br.pucpr.taskflow.task.domain.port;

import br.pucpr.taskflow.task.domain.model.Project;
import br.pucpr.taskflow.task.domain.model.ProjectStatus;
import br.pucpr.taskflow.task.domain.pagination.PageRequest;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Porta de persistência para projetos.
 *
 * <p>Os casos de uso trabalham com esta abstração e não dependem diretamente de MongoDB,
 * Panache ou qualquer detalhe de infraestrutura.</p>
 */
public interface ProjectRepository {

    /**
     * Insere ou atualiza um projeto.
     *
     * @param project projeto a ser persistido.
     * @return projeto persistido.
     */
    Project save(Project project);

    /**
     * Busca um projeto pelo identificador.
     *
     * @param id identificador do projeto.
     * @return projeto encontrado, quando existir.
     */
    Optional<Project> findById(String id);

    /**
     * Lista projetos aplicando filtros opcionais e paginação.
     *
     * @param ownerId dono do projeto; pode ser {@code null}.
     * @param status status do projeto; pode ser {@code null}.
     * @param pageRequest paginação da consulta.
     * @return projetos encontrados.
     */
    List<Project> search(UUID ownerId, ProjectStatus status, PageRequest pageRequest);

    /**
     * Remove um projeto pelo identificador.
     *
     * @param id identificador do projeto.
     * @return {@code true} quando um projeto foi removido.
     */
    boolean deleteById(String id);
}