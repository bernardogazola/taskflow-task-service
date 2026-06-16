package br.pucpr.taskflow.task.domain.port;

import br.pucpr.taskflow.task.domain.model.Task;
import br.pucpr.taskflow.task.domain.model.TaskStatus;
import br.pucpr.taskflow.task.domain.pagination.PageRequest;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Porta de persistência para tarefas.
 *
 * <p>Os casos de uso trabalham com esta abstração e não dependem diretamente de MongoDB,
 * Panache ou qualquer detalhe de infraestrutura.</p>
 */
public interface TaskRepository {

    /**
     * Insere ou atualiza uma tarefa.
     *
     * @param task tarefa a ser persistida.
     * @return tarefa persistida.
     */
    Task save(Task task);

    /**
     * Busca uma tarefa pelo identificador.
     *
     * @param id identificador da tarefa.
     * @return tarefa encontrada, quando existir.
     */
    Optional<Task> findById(String id);

    /**
     * Lista tarefas aplicando filtros opcionais e paginação.
     *
     * @param projectId projeto da tarefa; pode ser {@code null}.
     * @param status status da tarefa; pode ser {@code null}.
     * @param assigneeId responsável pela tarefa; pode ser {@code null}.
     * @param pageRequest paginação da consulta.
     * @return tarefas encontradas.
     */
    List<Task> search(String projectId, TaskStatus status, UUID assigneeId, PageRequest pageRequest);

    /**
     * Remove uma tarefa pelo identificador.
     *
     * @param id identificador da tarefa.
     * @return {@code true} quando uma tarefa foi removida.
     */
    boolean deleteById(String id);
}