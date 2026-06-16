package br.pucpr.taskflow.task.domain.pagination;

/**
 * Requisição simples de paginação usada pelas portas do domínio.
 *
 * <p>Evita consultas sem limite e mantém a paginação independente de MongoDB,
 * Panache ou qualquer detalhe de infraestrutura.</p>
 *
 * @param page índice da página, começando em zero.
 * @param size quantidade de itens por página.
 */
public record PageRequest(int page, int size) {

    private static final int MAX_SIZE = 100;

    public PageRequest {
        if (page < 0) {
            throw new IllegalArgumentException("Page index cannot be negative.");
        }
        if (size <= 0) {
            throw new IllegalArgumentException("Page size must be greater than zero.");
        }
        if (size > MAX_SIZE) {
            throw new IllegalArgumentException("Page size cannot be greater than " + MAX_SIZE + ".");
        }
    }

    public int offset() {
        return page * size;
    }

    public static PageRequest of(int page, int size) {
        return new PageRequest(page, size);
    }
}