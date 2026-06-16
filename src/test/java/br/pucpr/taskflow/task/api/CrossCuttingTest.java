package br.pucpr.taskflow.task.api;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.pucpr.taskflow.task.testsupport.TestTokens;
import io.quarkus.test.junit.QuarkusTest;
import java.util.UUID;
import org.junit.jupiter.api.Test;

@QuarkusTest
class CrossCuttingTest {

    @Test
    void openApiDocumentDeclaresBearerScheme() {
        String document = given()
                .when()
                .get("/q/openapi")
                .then()
                .statusCode(200)
                .extract()
                .asString();

        assertTrue(document.contains("bearerAuth"));
        assertTrue(document.contains("bearer"));
        assertTrue(document.contains("JWT"));
    }

    @Test
    void unmatchedRouteReturns404NotWrapped500() {
        given()
                .when()
                .get("/rota-inexistente-" + UUID.randomUUID())
                .then()
                .statusCode(404);
    }

    @Test
    void correlationIdEchoedWhenProvided() {
        String correlationId = UUID.randomUUID().toString();

        given()
                .header("Authorization", "Bearer " + TestTokens.member())
                .header("X-Correlation-Id", correlationId)
                .when()
                .get("/tasks")
                .then()
                .statusCode(200)
                .header("X-Correlation-Id", correlationId);
    }

    @Test
    void correlationIdGeneratedWhenAbsent() {
        String generated = given()
                .header("Authorization", "Bearer " + TestTokens.member())
                .when()
                .get("/tasks")
                .then()
                .statusCode(200)
                .extract()
                .header("X-Correlation-Id");

        assertNotNull(generated);
        assertFalse(generated.isBlank());
    }
}