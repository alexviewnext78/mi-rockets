package com.astrobookings.rockets.api;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RocketFleetE2ETest {
    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/api/rockets";
        deleteAllRockets();
    }

    @AfterEach
    void tearDown() {
        deleteAllRockets();
    }

    @Test
    void ac0021WhenUserVisitsFrontPageTheySeeAllFleetRockets() {
        createRocket(validRequest("Fleet Alpha"));

        ResponseEntity<JsonNode> response = restTemplate.getForEntity(baseUrl, JsonNode.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isArray());
        assertTrue(containsRocket(response.getBody(), "Fleet Alpha"));
    }

    @Test
    void ac0022WhenUserAddsRocketTheySeeItInTheList() {
        Map<String, Object> request = validRequest("Fleet Bravo");

        ResponseEntity<JsonNode> createResponse = restTemplate.postForEntity(baseUrl, request, JsonNode.class);

        assertEquals(HttpStatus.CREATED, createResponse.getStatusCode());
        assertNotNull(createResponse.getBody().get("id"));

        ResponseEntity<JsonNode> listResponse = restTemplate.getForEntity(baseUrl, JsonNode.class);
        assertTrue(containsRocket(listResponse.getBody(), "Fleet Bravo"));
    }

    @Test
    void ac0023WhenUserUpdatesRocketTheySeeUpdatedDetailsInTheList() {
        ResponseEntity<JsonNode> createResponse =
                restTemplate.postForEntity(baseUrl, validRequest("Fleet Charlie"), JsonNode.class);
        String id = createResponse.getBody().get("id").asText();

        Map<String, Object> updateRequest = validRequest("Fleet Charlie Updated");
        updateRequest.put("serial_number", "E2E-SER-UPDATED");
        updateRequest.put("capacity", 7);
        updateRequest.put("range", "Mars");
        updateRequest.put("status", "Inactive");

        ResponseEntity<JsonNode> updateResponse = restTemplate.exchange(
                baseUrl + "/" + id,
                HttpMethod.PUT,
                new HttpEntity<>(updateRequest),
                JsonNode.class);

        assertEquals(HttpStatus.OK, updateResponse.getStatusCode());
        assertEquals("Fleet Charlie Updated", updateResponse.getBody().get("name").asText());
        assertEquals("E2E-SER-UPDATED", updateResponse.getBody().get("serial_number").asText());
        assertEquals(7, updateResponse.getBody().get("capacity").asInt());
        assertEquals("Mars", updateResponse.getBody().get("range").asText());
        assertEquals("Inactive", updateResponse.getBody().get("status").asText());

        ResponseEntity<JsonNode> listResponse = restTemplate.getForEntity(baseUrl, JsonNode.class);
        JsonNode rocket = findRocket(listResponse.getBody(), "Fleet Charlie Updated");
        assertNotNull(rocket);
        assertEquals(id, rocket.get("id").asText());
    }

    @Test
    void ac0024WhenUserDeactivatesRocketTheyDoNotSeeItInTheList() {
        ResponseEntity<JsonNode> createResponse =
                restTemplate.postForEntity(baseUrl, validRequest("Fleet Delta"), JsonNode.class);
        String id = createResponse.getBody().get("id").asText();

        ResponseEntity<Void> deactivateResponse =
                restTemplate.exchange(baseUrl + "/" + id, HttpMethod.DELETE, null, Void.class);

        assertEquals(HttpStatus.OK, deactivateResponse.getStatusCode());

        ResponseEntity<JsonNode> listResponse = restTemplate.getForEntity(baseUrl, JsonNode.class);
        assertFalse(containsRocket(listResponse.getBody(), "Fleet Delta"));
    }

    @Test
    void ac0025WhenUserAddsRocketWithInvalidDetailsTheySeeErrorMessage() {
        Map<String, Object> invalidRequest = validRequest("Fleet Echo");
        invalidRequest.put("capacity", 10);

        ResponseEntity<JsonNode> response =
                restTemplate.postForEntity(baseUrl, invalidRequest, JsonNode.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody().get("message"));
        assertFalse(response.getBody().get("message").asText().isBlank());
    }

    @Test
    void ac0026WhenUserUpdatesRocketWithInvalidDetailsTheySeeErrorMessage() {
        ResponseEntity<JsonNode> createResponse =
                restTemplate.postForEntity(baseUrl, validRequest("Fleet Foxtrot"), JsonNode.class);
        String id = createResponse.getBody().get("id").asText();
        Map<String, Object> invalidRequest = validRequest("Fleet Foxtrot");
        invalidRequest.put("range", "Jupiter");

        ResponseEntity<JsonNode> response = restTemplate.exchange(
                baseUrl + "/" + id,
                HttpMethod.PUT,
                new HttpEntity<>(invalidRequest),
                JsonNode.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody().get("message"));
        assertFalse(response.getBody().get("message").asText().isBlank());
    }

    @Test
    void ac0027WhenUserDeactivatesUnknownRocketTheySeeErrorMessage() {
        String unknownId = "R-" + UUID.randomUUID();

        ResponseEntity<JsonNode> response =
                restTemplate.exchange(baseUrl + "/" + unknownId, HttpMethod.DELETE, null, JsonNode.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody().get("message"));
        assertFalse(response.getBody().get("message").asText().isBlank());
    }

    private Map<String, Object> validRequest(String name) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("name", name);
        request.put("serial_number", "E2E-SER-" + UUID.randomUUID());
        request.put("capacity", 5);
        request.put("range", "Earth orbit");
        request.put("status", "Active");
        return request;
    }

    private ResponseEntity<JsonNode> createRocket(Map<String, Object> request) {
        return restTemplate.postForEntity(baseUrl, request, JsonNode.class);
    }

    private void deleteAllRockets() {
        ResponseEntity<JsonNode> response = restTemplate.getForEntity(baseUrl, JsonNode.class);
        if (!response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || !response.getBody().isArray()) {
            return;
        }

        for (JsonNode rocket : response.getBody()) {
            restTemplate.exchange(
                    baseUrl + "/" + rocket.get("id").asText(),
                    HttpMethod.DELETE,
                    null,
                    Void.class);
        }
    }

    private boolean containsRocket(JsonNode rockets, String name) {
        return findRocket(rockets, name) != null;
    }

    private JsonNode findRocket(JsonNode rockets, String name) {
        if (rockets == null || !rockets.isArray()) {
            return null;
        }
        for (JsonNode rocket : rockets) {
            if (name.equals(rocket.get("name").asText())) {
                return rocket;
            }
        }
        return null;
    }
}
