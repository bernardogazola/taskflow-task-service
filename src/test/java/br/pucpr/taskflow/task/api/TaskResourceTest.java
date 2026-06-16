package br.pucpr.taskflow.task.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import br.pucpr.taskflow.task.testsupport.TestTokens;
import com.azure.messaging.servicebus.ServiceBusClientBuilder;
import com.azure.messaging.servicebus.ServiceBusReceivedMessage;
import com.azure.messaging.servicebus.ServiceBusReceiverClient;
import com.azure.messaging.servicebus.models.ServiceBusReceiveMode;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.junit.jupiter.api.Test;

@QuarkusTest
class TaskResourceTest {

    @Inject
    ServiceBusClientBuilder clientBuilder;

    @Inject
    ObjectMapper objectMapper;

    @ConfigProperty(name = "servicebus.topic")
    String topic;

    @ConfigProperty(name = "servicebus.subscription", defaultValue = "user-notifications")
    String subscription;

    @Test
    void managerCreatesTaskReturns201WithLocation() {
        String managerToken = TestTokens.manager();
        String projectId = createProject(managerToken);

        String id = given()
                .header("Authorization", "Bearer " + managerToken)
                .contentType(ContentType.JSON)
                .body("""
                        {"title":"Planejar sprint","description":"d","priority":"HIGH","projectId":"%s"}"""
                        .formatted(projectId))
                .when()
                .post("/tasks")
                .then()
                .statusCode(201)
                .header("Location", notNullValue())
                .body("id", notNullValue())
                .body("title", equalTo("Planejar sprint"))
                .body("status", equalTo("PENDING"))
                .body("priority", equalTo("HIGH"))
                .body("projectId", equalTo(projectId))
                .body("createdAt", notNullValue())
                .extract()
                .path("id");

        given()
                .header("Authorization", "Bearer " + TestTokens.member())
                .when()
                .get("/tasks/" + id)
                .then()
                .statusCode(200)
                .body("id", equalTo(id));
    }

    @Test
    void createTaskWithAssigneePublishesTaskCreatedWithAssignee() {
        UUID creator = UUID.randomUUID();
        UUID assignee = UUID.randomUUID();
        String managerToken = TestTokens.manager(creator);
        String projectId = createProject(managerToken);

        String id = given()
                .header("Authorization", "Bearer " + managerToken)
                .contentType(ContentType.JSON)
                .body("""
                        {"title":"Com responsável","projectId":"%s","assigneeId":"%s"}"""
                        .formatted(projectId, assignee))
                .when()
                .post("/tasks")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        Map<String, JsonNode> events = drainEventsForTask(id, 1);

        assertTrue(events.containsKey("TaskCreated"));

        JsonNode created = events.get("TaskCreated").get("data");
        assertEquals(id, created.get("taskId").asText());
        assertEquals(projectId, created.get("projectId").asText());
        assertEquals(creator.toString(), created.get("creatorId").asText());
        assertEquals(assignee.toString(), created.get("assigneeId").asText());
    }

    @Test
    void assignTaskPublishesTaskAssigned() {
        UUID creator = UUID.randomUUID();
        String managerToken = TestTokens.manager(creator);
        String projectId = createProject(managerToken);

        String id = given()
                .header("Authorization", "Bearer " + managerToken)
                .contentType(ContentType.JSON)
                .body("""
                        {"title":"Para atribuir","projectId":"%s"}"""
                        .formatted(projectId))
                .when()
                .post("/tasks")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        drainEventsForTask(id, 1);

        UUID assignee = UUID.randomUUID();

        given()
                .header("Authorization", "Bearer " + managerToken)
                .contentType(ContentType.JSON)
                .body("""
                        {"assigneeId":"%s"}"""
                        .formatted(assignee))
                .when()
                .patch("/tasks/" + id + "/assignee")
                .then()
                .statusCode(200)
                .body("assigneeId", equalTo(assignee.toString()));

        Map<String, JsonNode> events = drainEventsForTask(id, 1);

        assertTrue(events.containsKey("TaskAssigned"));

        JsonNode assigned = events.get("TaskAssigned").get("data");
        assertEquals(id, assigned.get("taskId").asText());
        assertEquals(assignee.toString(), assigned.get("assigneeId").asText());
        assertEquals(creator.toString(), assigned.get("assignedBy").asText());
    }

    @Test
    void memberCannotCreateTaskReturns403() {
        given()
                .header("Authorization", "Bearer " + TestTokens.member())
                .contentType(ContentType.JSON)
                .body("""
                        {"title":"Bloqueada","projectId":"p"}""")
                .when()
                .post("/tasks")
                .then()
                .statusCode(403)
                .body("code", equalTo("FORBIDDEN"))
                .body("message", equalTo("Acesso negado."));
    }

    @Test
    void memberCannotAssignTaskReturns403() {
        String managerToken = TestTokens.manager();
        String projectId = createProject(managerToken);

        String id = given()
                .header("Authorization", "Bearer " + managerToken)
                .contentType(ContentType.JSON)
                .body("""
                        {"title":"X","projectId":"%s"}"""
                        .formatted(projectId))
                .when()
                .post("/tasks")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        given()
                .header("Authorization", "Bearer " + TestTokens.member())
                .contentType(ContentType.JSON)
                .body("""
                        {"assigneeId":"%s"}"""
                        .formatted(UUID.randomUUID()))
                .when()
                .patch("/tasks/" + id + "/assignee")
                .then()
                .statusCode(403)
                .body("code", equalTo("FORBIDDEN"));
    }

    @Test
    void noTokenReturns401() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"title":"Sem token","projectId":"p"}""")
                .when()
                .post("/tasks")
                .then()
                .statusCode(401)
                .body("code", equalTo("UNAUTHORIZED"));
    }

    @Test
    void blankTitleReturns400ValidationError() {
        String managerToken = TestTokens.manager();
        String projectId = createProject(managerToken);

        given()
                .header("Authorization", "Bearer " + managerToken)
                .contentType(ContentType.JSON)
                .body("""
                        {"title":"   ","projectId":"%s"}"""
                        .formatted(projectId))
                .when()
                .post("/tasks")
                .then()
                .statusCode(400)
                .body("code", equalTo("VALIDATION_ERROR"))
                .body("details[0].field", equalTo("title"));
    }

    @Test
    void getUnknownReturns404TaskNotFound() {
        given()
                .header("Authorization", "Bearer " + TestTokens.member())
                .when()
                .get("/tasks/" + UUID.randomUUID())
                .then()
                .statusCode(404)
                .body("code", equalTo("TASK_NOT_FOUND"))
                .body("message", equalTo("Tarefa não encontrada."))
                .body("timestamp", notNullValue())
                .body("path", startsWith("/tasks/"));
    }

    @Test
    void createTaskWithUnknownProjectReturns404ProjectNotFound() {
        given()
                .header("Authorization", "Bearer " + TestTokens.manager())
                .contentType(ContentType.JSON)
                .body("""
                        {"title":"Sem projeto","projectId":"missing-project"}""")
                .when()
                .post("/tasks")
                .then()
                .statusCode(404)
                .body("code", equalTo("PROJECT_NOT_FOUND"))
                .body("message", equalTo("Projeto não encontrado."));
    }

    @Test
    void illegalStatusTransitionReturns409() {
        String managerToken = TestTokens.manager();
        String projectId = createProject(managerToken);

        String id = given()
                .header("Authorization", "Bearer " + managerToken)
                .contentType(ContentType.JSON)
                .body("""
                        {"title":"Status","projectId":"%s"}"""
                        .formatted(projectId))
                .when()
                .post("/tasks")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        given()
                .header("Authorization", "Bearer " + managerToken)
                .contentType(ContentType.JSON)
                .body("""
                        {"status":"DONE"}""")
                .when()
                .patch("/tasks/" + id + "/status")
                .then()
                .statusCode(200)
                .body("status", equalTo("DONE"));

        given()
                .header("Authorization", "Bearer " + managerToken)
                .contentType(ContentType.JSON)
                .body("""
                        {"status":"PENDING"}""")
                .when()
                .patch("/tasks/" + id + "/status")
                .then()
                .statusCode(409)
                .body("code", equalTo("INVALID_STATUS_TRANSITION"))
                .body("message", equalTo("Transição de status inválida."));
    }

    @Test
    void fullCrudHappyPath() {
        String managerToken = TestTokens.manager();
        String projectId = createProject(managerToken);

        String id = given()
                .header("Authorization", "Bearer " + managerToken)
                .contentType(ContentType.JSON)
                .body("""
                        {"title":"Inicial","description":"d","projectId":"%s"}"""
                        .formatted(projectId))
                .when()
                .post("/tasks")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        given()
                .header("Authorization", "Bearer " + managerToken)
                .contentType(ContentType.JSON)
                .body("""
                        {"title":"Renomeada","priority":"HIGH"}""")
                .when()
                .put("/tasks/" + id)
                .then()
                .statusCode(200)
                .body("title", equalTo("Renomeada"))
                .body("priority", equalTo("HIGH"))
                .body("description", equalTo("d"));

        given()
                .header("Authorization", "Bearer " + managerToken)
                .contentType(ContentType.JSON)
                .body("""
                        {"status":"IN_PROGRESS"}""")
                .when()
                .patch("/tasks/" + id + "/status")
                .then()
                .statusCode(200)
                .body("status", equalTo("IN_PROGRESS"));

        given()
                .header("Authorization", "Bearer " + managerToken)
                .when()
                .get("/tasks?projectId=" + projectId + "&page=0&size=20")
                .then()
                .statusCode(200)
                .body("find { it.id == '%s' }.title".formatted(id), equalTo("Renomeada"));

        given()
                .header("Authorization", "Bearer " + managerToken)
                .when()
                .delete("/tasks/" + id)
                .then()
                .statusCode(204);

        given()
                .header("Authorization", "Bearer " + managerToken)
                .when()
                .get("/tasks/" + id)
                .then()
                .statusCode(404)
                .body("code", equalTo("TASK_NOT_FOUND"));
    }

    @Test
    void createTaskStampsCorrelationIdOnPublishedMessage() {
        String managerToken = TestTokens.manager();
        String projectId = createProject(managerToken);
        String correlationId = UUID.randomUUID().toString();

        String id = given()
                .header("Authorization", "Bearer " + managerToken)
                .header("X-Correlation-Id", correlationId)
                .contentType(ContentType.JSON)
                .body("""
                        {"title":"Com correlação","projectId":"%s"}"""
                        .formatted(projectId))
                .when()
                .post("/tasks")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        assertEquals(correlationId, drainCorrelationIdForTask(id));
    }

    private String createProject(String token) {
        return given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body("""
                        {"name":"Projeto Teste","description":"Projeto criado pelo teste"}""")
                .when()
                .post("/projects")
                .then()
                .statusCode(201)
                .extract()
                .path("id");
    }

    private Map<String, JsonNode> drainEventsForTask(String taskId, int expected) {
        Map<String, JsonNode> found = new HashMap<>();

        ServiceBusReceiverClient receiver = clientBuilder
                .receiver()
                .topicName(topic)
                .subscriptionName(subscription)
                .receiveMode(ServiceBusReceiveMode.RECEIVE_AND_DELETE)
                .buildClient();

        try {
            long deadline = System.nanoTime() + Duration.ofSeconds(15).toNanos();

            while (found.size() < expected && System.nanoTime() < deadline) {
                for (ServiceBusReceivedMessage message : receiver.receiveMessages(10, Duration.ofSeconds(5))) {
                    JsonNode envelope = parse(message);
                    JsonNode data = envelope.get("data");

                    if (data != null && data.hasNonNull("taskId") && taskId.equals(data.get("taskId").asText())) {
                        found.put(envelope.get("eventType").asText(), envelope);
                    }
                }
            }
        } finally {
            receiver.close();
        }

        if (found.size() < expected) {
            fail("Tempo esgotado esperando " + expected + " evento(s) para a tarefa " + taskId
                    + "; recebidos: " + found.keySet());
        }

        return found;
    }

    private String drainCorrelationIdForTask(String taskId) {
        ServiceBusReceiverClient receiver = clientBuilder
                .receiver()
                .topicName(topic)
                .subscriptionName(subscription)
                .receiveMode(ServiceBusReceiveMode.RECEIVE_AND_DELETE)
                .buildClient();

        try {
            long deadline = System.nanoTime() + Duration.ofSeconds(15).toNanos();

            while (System.nanoTime() < deadline) {
                for (ServiceBusReceivedMessage message : receiver.receiveMessages(10, Duration.ofSeconds(5))) {
                    JsonNode data = parse(message).get("data");

                    if (data != null && data.hasNonNull("taskId") && taskId.equals(data.get("taskId").asText())) {
                        return message.getCorrelationId();
                    }
                }
            }
        } finally {
            receiver.close();
        }

        fail("Tempo esgotado esperando a mensagem da tarefa " + taskId);
        return null;
    }

    private JsonNode parse(ServiceBusReceivedMessage message) {
        try {
            return objectMapper.readTree(message.getBody().toBytes());
        } catch (IOException exception) {
            throw new IllegalStateException("JSON de evento inválido", exception);
        }
    }
}