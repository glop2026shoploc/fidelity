package com.glop.fidelity.in.restapi.controller;

import com.glop.fidelity.FidelityApplication;
import io.jsonwebtoken.Jwts;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;

import javax.crypto.SecretKey;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@SpringBootTest(classes = FidelityApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:fidelity-security;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.jpa.hibernate.ddl-auto=create-drop",
                "spring.flyway.enabled=false",
                "app.secret-key=test-signing-key-must-be-at-least-32-bytes-long"
        })
class FidelitySecurityTest {

    @LocalServerPort
    int port;

    @Autowired
    SecretKey jwtKey;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.basePath = "";
    }

    @Test
    void requestWithoutTokenIsRejected() {
        given().when().get("/api/fidelity/me").then().statusCode(401);
    }

    @Test
    void requestWithValidClientTokenReturnsClientClaims() {
        UUID userId = UUID.randomUUID();
        UUID clientId = UUID.randomUUID();
        UUID cityId = UUID.randomUUID();
        String token = Jwts.builder()
                .subject("client@test.fr")
                .claim("userId", userId.toString())
                .claim("clientId", clientId.toString())
                .claim("cityId", cityId.toString())
                .claim("role", "CLIENT")
                .signWith(jwtKey)
                .compact();

        given()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
        .when()
                .get("/api/fidelity/me")
        .then()
                .statusCode(200)
                .body("userId", equalTo(userId.toString()))
                .body("clientId", equalTo(clientId.toString()))
                .body("cityId", equalTo(cityId.toString()))
                .body("role", equalTo("CLIENT"));
    }
}
