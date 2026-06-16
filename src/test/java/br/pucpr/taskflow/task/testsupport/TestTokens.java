package br.pucpr.taskflow.task.testsupport;

import io.smallrye.jwt.build.Jwt;
import java.time.Duration;
import java.util.UUID;

/**
 * Helper de testes para gerar JWTs RS256 válidos.
 *
 * <p>O Task Service não emite tokens em runtime. Este helper existe apenas em escopo
 * de teste para simular tokens emitidos pelo User Service.</p>
 */
public final class TestTokens {

    private static final String ISSUER = "taskflow-user-service";
    private static final Duration LIFESPAN = Duration.ofHours(1);

    private TestTokens() {
    }

    public static String forRole(UUID userId, String role) {
        return Jwt.issuer(ISSUER)
                .subject(userId.toString())
                .claim("email", "user@example.com")
                .claim("role", role)
                .expiresIn(LIFESPAN)
                .sign();
    }

    public static String member() {
        return forRole(UUID.randomUUID(), "MEMBER");
    }

    public static String member(UUID userId) {
        return forRole(userId, "MEMBER");
    }

    public static String manager() {
        return forRole(UUID.randomUUID(), "MANAGER");
    }

    public static String manager(UUID userId) {
        return forRole(userId, "MANAGER");
    }

    public static String admin() {
        return forRole(UUID.randomUUID(), "ADMIN");
    }
}