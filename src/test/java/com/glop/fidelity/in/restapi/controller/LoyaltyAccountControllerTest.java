package com.glop.fidelity.in.restapi.controller;

import com.glop.fidelity.FidelityApplication;
import com.glop.fidelity.out.postgresdb.entity.LoyaltyAccountEntity;
import com.glop.fidelity.out.postgresdb.repository.LoyaltyAccountRepository;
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
                "spring.datasource.url=jdbc:h2:mem:fidelity-account;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.jpa.hibernate.ddl-auto=create-drop",
                "spring.flyway.enabled=false",
                "app.secret-key=test-signing-key-must-be-at-least-32-bytes-long"
        })
class LoyaltyAccountControllerTest {

    @LocalServerPort
    int port;

    @Autowired
    SecretKey jwtKey;

    @Autowired
    LoyaltyAccountRepository loyaltyAccountRepository;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.basePath = "";
        loyaltyAccountRepository.deleteAll();
    }

    @Test
    void testRequestWithoutTokenIsRejected() {
        given().when().get("/api/fidelity/loyalty-account/account").then().statusCode(401);
    }

    @Test
    void testClientWithAccountGetsPointsBalance() {
        UUID clientId = UUID.randomUUID();
        LoyaltyAccountEntity account = new LoyaltyAccountEntity(clientId, UUID.randomUUID(), "QR-" + clientId);
        account.setPointsBalance(150);
        loyaltyAccountRepository.save(account);

        given().header(HttpHeaders.AUTHORIZATION, "Bearer " + token(clientId, "CLIENT"))
                .when().get("/api/fidelity/loyalty-account/account")
                .then()
                .statusCode(200)
                .body("pointsBalance", equalTo(150));
    }

    @Test
    void testClientWithoutAccountGetsNotFound() {
        given().header(HttpHeaders.AUTHORIZATION, "Bearer " + token(UUID.randomUUID(), "CLIENT"))
                .when().get("/api/fidelity/loyalty-account/account")
                .then()
                .statusCode(404);
    }

    @Test
    void testUserWithoutClientIdIsForbidden() {
        given().header(HttpHeaders.AUTHORIZATION, "Bearer " + token(null, "SHOPKEEPER"))
                .when().get("/api/fidelity/loyalty-account/account")
                .then()
                .statusCode(403);
    }

    private String token(UUID clientId, String role) {
        var builder = Jwts.builder()
                .subject("user@test.fr")
                .claim("userId", UUID.randomUUID().toString())
                .claim("cityId", UUID.randomUUID().toString())
                .claim("role", role);
        if (clientId != null) {
            builder.claim("clientId", clientId.toString());
        }
        return builder.signWith(jwtKey).compact();
    }
}
