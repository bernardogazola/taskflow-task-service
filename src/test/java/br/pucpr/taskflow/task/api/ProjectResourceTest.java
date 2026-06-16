package br.pucpr.taskflow.task.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.startsWith;

import br.pucpr.taskflow.task.testsupport.TestTokens;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import java.util.UUID;
import org.junit.jupiter.api.Test;

@QuarkusTest
class ProjectResourceTest {

    @Test
    void managerCreatesProjectReturns201WithLocation() {
        UUID owner = UUID.randomUUID();

        String id = given()
                .header("Authorization", "Bearer " + TestTokens.manager(owner))
                .contentType(ContentType.JSON)
                .body("""
                        {"name":"Plataforma","description":"Projeto da plataforma"}""")
                .when()
                .post("/projects")
                .then()
                .statusCode(201)
                .header("Location", notNullValue())
                .body("id", notNullValue())
                .body("name", equalTo("Plataforma"))
                .body("description", equalTo("Projeto da plataforma"))
                .body("status", equalTo("ACTIVE"))
                .body("ownerId", equalTo(owner.toString()))
                .body("createdAt", notNullValue())
                .extract()
                .path("id");

        given()
                .header("Authorization", "Bearer " + TestTokens.member())
                .when()
                .get("/projects/" + id)
                .then()
                .statusCode(200)
                .body("id", equalTo(id));
    }

    @Test
    void memberCannotCreateProjectReturns403() {
        given()
                .header("Authorization", "Bearer " + TestTokens.member())
                .contentType(ContentType.JSON)
                .body("""
                        {"name":"Bloqueado","description":null}""")
                .when()
                .post("/projects")
                .then()
                .statusCode(403)
                .body("code", equalTo("FORBIDDEN"))
                .body("message", equalTo("Acesso negado."));
    }

    @Test
    void noTokenReturns401() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"name":"Sem token"}""")
                .when()
                .post("/projects")
                .then()
                .statusCode(401)
                .body("code", equalTo("UNAUTHORIZED"));
    }

    @Test
    void blankNameReturns400ValidationError() {
        given()
                .header("Authorization", "Bearer " + TestTokens.manager())
                .contentType(ContentType.JSON)
                .body("""
                        {"name":"   ","description":"x"}""")
                .when()
                .post("/projects")
                .then()
                .statusCode(400)
                .body("code", equalTo("VALIDATION_ERROR"))
                .body("details[0].field", equalTo("name"));
    }

    @Test
    void getUnknownReturns404ProjectNotFound() {
        given()
                .header("Authorization", "Bearer " + TestTokens.member())
                .when()
                .get("/projects/" + UUID.randomUUID())
                .then()
                .statusCode(404)
                .body("code", equalTo("PROJECT_NOT_FOUND"))
                .body("message", equalTo("Projeto não encontrado."))
                .body("timestamp", notNullValue())
                .body("path", startsWith("/projects/"));
    }

    @Test
    void fullCrudHappyPath() {
        UUID owner = UUID.randomUUID();
        String managerToken = TestTokens.manager(owner);

        String id = given()
                .header("Authorization", "Bearer " + managerToken)
                .contentType(ContentType.JSON)
                .body("""
                        {"name":"Inicial","description":"d"}""")
                .when()
                .post("/projects")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        given()
                .header("Authorization", "Bearer " + managerToken)
                .contentType(ContentType.JSON)
                .body("""
                        {"name":"Renomeado","status":"ARCHIVED"}""")
                .when()
                .put("/projects/" + id)
                .then()
                .statusCode(200)
                .body("name", equalTo("Renomeado"))
                .body("status", equalTo("ARCHIVED"))
                .body("description", equalTo("d"));

        given()
                .header("Authorization", "Bearer " + managerToken)
                .when()
                .get("/projects?ownerId=" + owner + "&page=0&size=20")
                .then()
                .statusCode(200)
                .body("find { it.id == '%s' }.name".formatted(id), equalTo("Renomeado"));

        given()
                .header("Authorization", "Bearer " + managerToken)
                .when()
                .delete("/projects/" + id)
                .then()
                .statusCode(204);

        given()
                .header("Authorization", "Bearer " + managerToken)
                .when()
                .get("/projects/" + id)
                .then()
                .statusCode(404)
                .body("code", equalTo("PROJECT_NOT_FOUND"));
    }
}