package br.pucpr.taskflow.task.api.security;

import io.quarkus.security.ForbiddenException;
import io.quarkus.security.UnauthorizedException;
import java.util.UUID;
import org.eclipse.microprofile.jwt.JsonWebToken;

/**
 * Identidade do chamador autenticado.
 *
 * <p>Centraliza a leitura do {@code sub} e do papel do usuário no JWT. A autorização
 * por papel é feita de forma programática porque o token usa a claim simples {@code role}.</p>
 */
public record Caller(UUID id, String role) {

    public static Caller from(JsonWebToken jwt) {
        if (jwt == null || jwt.getSubject() == null || jwt.getSubject().isBlank()) {
            throw new UnauthorizedException("Missing token subject.");
        }

        try {
            UUID id = UUID.fromString(jwt.getSubject());
            String role = jwt.getClaim("role");

            if (role == null || role.isBlank()) {
                throw new UnauthorizedException("Missing role claim.");
            }

            return new Caller(id, role);
        } catch (IllegalArgumentException exception) {
            throw new UnauthorizedException("Invalid token subject.");
        }
    }

    /**
     * Exige que o chamador tenha papel de gerente ou administrador.
     */
    public void requireManagerOrAdmin() {
        if (!"MANAGER".equals(role) && !"ADMIN".equals(role)) {
            throw new ForbiddenException();
        }
    }
}