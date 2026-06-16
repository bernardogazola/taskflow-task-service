package br.pucpr.taskflow.task.domain.model;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Entidade de domínio que representa um projeto do TaskFlow.
 *
 * <p>Um projeto agrupa tarefas e pertence a um usuário. O {@code ownerId} é uma
 * referência ao usuário autenticado, mas o domínio não faz chamada síncrona ao
 * User Service para validá-lo.</p>
 */
public final class Project {

    private final String id;
    private String name;
    private String description;
    private final UUID ownerId;
    private ProjectStatus status;
    private final Instant createdAt;

    public Project(String id,
                   String name,
                   String description,
                   UUID ownerId,
                   ProjectStatus status,
                   Instant createdAt) {
        this.id = requireText(id, "id");
        this.name = requireText(name, "name");
        this.description = normalizeOptionalText(description, "description");
        this.ownerId = Objects.requireNonNull(ownerId, "ownerId must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    /**
     * Cria um novo projeto ativo.
     *
     * @param name nome do projeto.
     * @param description descrição do projeto; pode ser {@code null}.
     * @param ownerId usuário dono do projeto.
     * @param clock relógio usado para registrar o instante de criação.
     * @return projeto pronto para persistência.
     */
    public static Project create(String name, String description, UUID ownerId, Clock clock) {
        Objects.requireNonNull(clock, "clock must not be null");

        return new Project(
                UUID.randomUUID().toString(),
                name,
                description,
                ownerId,
                ProjectStatus.ACTIVE,
                Instant.now(clock)
        );
    }

    /**
     * Atualiza os campos mutáveis do projeto.
     *
     * <p>Campos nulos são ignorados, permitindo atualizações parciais.</p>
     */
    public void update(String name, String description, ProjectStatus status) {
        if (name != null) {
            this.name = requireText(name, "name");
        }
        if (description != null) {
            this.description = normalizeOptionalText(description, "description");
        }
        if (status != null) {
            this.status = status;
        }
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Project other)) {
            return false;
        }
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }

    private static String normalizeOptionalText(String value, String fieldName) {
        if (value == null) {
            return null;
        }
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}