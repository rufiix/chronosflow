package com.chronosflow.e2e;

import com.chronosflow.common.dto.ClickEventDTO;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.DockerComposeContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static io.restassured.RestAssured.given;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;

@Testcontainers
class ChronosFlowE2ETest {

    @Container
    public static DockerComposeContainer<?> environment =
            new DockerComposeContainer<>(new File("../docker-compose.yml"))
                    .withExposedService("chronos-gateway", 9000, Wait.forHttp("/actuator/health").forStatusCode(200).withStartupTimeout(Duration.ofMinutes(5)))
                    .withExposedService("chronos-query-api", 8085);


    @BeforeAll
    static void setUp() {
        RestAssured.baseURI = "http://" + environment.getServiceHost("chronos-gateway", 9000);
        RestAssured.port = environment.getServicePort("chronos-gateway", 9000);
    }

    @Test
    void testEventFlow() {
        String userId = "e2e-user-" + UUID.randomUUID();
        ClickEventDTO event = new ClickEventDTO();
        event.setUserId(userId);
        event.setTargetUrl("https://e2e-test.com");
        event.setIpAddress("8.8.8.8");
        event.setUserAgent("E2E Test Agent");

        // 1. Send event to ingestor via gateway
        given()
            .contentType(ContentType.JSON)
            .body(event)
        .when()
            .post("/api/v1/events")
        .then()
            .statusCode(202);

        // 2. Poll query-api until the event is found
        await().atMost(30, TimeUnit.SECONDS).pollInterval(1, TimeUnit.SECONDS).untilAsserted(() ->
            given()
                .queryParam("userId", userId)
            .when()
                .get("/api/v1/events/search")
            .then()
                .statusCode(200)
                .body("$", hasSize(1))
                .body("[0].userId", equalTo(userId))
                .body("[0].geolocation.country", equalTo("United States"))
        );
    }
}
