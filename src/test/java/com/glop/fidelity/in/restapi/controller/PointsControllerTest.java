package com.glop.fidelity.in.restapi.controller;

import com.glop.fidelity.FidelityApplication;
import com.glop.fidelity.out.postgresdb.entity.LoyaltyAccountEntity;
import com.glop.fidelity.out.postgresdb.entity.TransactionTypeEntity;
import com.glop.fidelity.out.postgresdb.repository.LoyaltyAccountRepository;
import com.glop.fidelity.out.postgresdb.repository.PointsTransactionRepository;
import com.glop.fidelity.out.postgresdb.repository.TransactionTypeRepository;
import io.jsonwebtoken.Jwts;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.transaction.support.TransactionTemplate;

import javax.crypto.SecretKey;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;

@SpringBootTest(classes = FidelityApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:fidelity-points;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.jpa.hibernate.ddl-auto=create-drop",
                "spring.flyway.enabled=false",
                "app.secret-key=test-signing-key-must-be-at-least-32-bytes-long"
        })
class PointsControllerTest {

    private static final UUID SHOP_ID = UUID.randomUUID();
    private static final UUID  CITY_ID = UUID.randomUUID();

    @LocalServerPort
    int port;

    @Autowired
    SecretKey jwtKey;

    @Autowired
    LoyaltyAccountRepository loyaltyAccountRepository;

    @Autowired
    PointsTransactionRepository pointsTransactionRepository;

    @Autowired
    TransactionTypeRepository transactionTypeRepository;

    @Autowired
    TransactionTemplate transactionTemplate;

    UUID clientId;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.basePath = "/api/fidelity";
        pointsTransactionRepository.deleteAll();
        loyaltyAccountRepository.deleteAll();
        // Flyway est désactivé : les types de mouvement insérés par V1.0.0 sont recréés ici
        for (String name : List.of("EARN", "REDEEM")) {
            if (transactionTypeRepository.findByName(name).isEmpty()) {
                transactionTypeRepository.save(new TransactionTypeEntity(name));
            }
        }
        clientId = UUID.randomUUID();
        LoyaltyAccountEntity account = new LoyaltyAccountEntity(clientId, UUID.randomUUID(), "QR-" + clientId);
        account.setPointsBalance(150);
        loyaltyAccountRepository.save(account);
    }

    @Test
    void testGetPointsBalanceReturnsBalance() {
        asClient(clientId)
                .when().get("/clients/{clientId}/points", clientId)
                .then()
                .statusCode(200)
                .body("pointsBalance", equalTo(150));
    }

    @Test
    void testGetPointsBalanceWithoutAccountReturnsNotFound() {
        UUID otherClient = UUID.randomUUID();
        asClient(otherClient)
                .when().get("/clients/{clientId}/points", otherClient)
                .then()
                .statusCode(404);
    }

    @Test
    void testRequestWithoutTokenIsRejected() {
        given().when().get("/clients/{clientId}/points", clientId).then().statusCode(401);
    }

    @Test
    void testClientCannotReadAnotherClientsPoints() {
        asClient(UUID.randomUUID())
                .when().get("/clients/{clientId}/points", clientId)
                .then()
                .statusCode(403);
    }

    @Test
    void testSpendPointsDebitsBalanceAndRecordsTransaction() {
        UUID orderId = UUID.randomUUID();

        spend(clientId, orderId, 60).then().statusCode(204);

        assertThat(balance()).isEqualTo(90);
        List<Object[]> transactions = transactions();
        assertThat(transactions).hasSize(1);
        assertThat(transactions.getFirst()).containsExactly("REDEEM", -60, orderId, SHOP_ID);
    }

    @Test
    void testSpendPointsTwiceForSameOrderDebitsOnce() {
        UUID orderId = UUID.randomUUID();

        spend(clientId, orderId, 60).then().statusCode(204);
        spend(clientId, orderId, 60).then().statusCode(204);

        assertThat(balance()).isEqualTo(90);
        assertThat(transactions()).hasSize(1);
    }

    @Test
    void testSpendPointsWithTooLowBalanceReturnsConflict() {
        spend(clientId, UUID.randomUUID(), 200)
                .then()
                .statusCode(409)
                .body("detail", equalTo("Solde insuffisant : vous avez 150 pts sur les 200 pts nécessaires."));

        assertThat(balance()).isEqualTo(150);
        assertThat(transactions()).isEmpty();
    }

    @Test
    void testSpendPointsWithNonPositivePointsReturnsBadRequest() {
        spend(clientId, UUID.randomUUID(), 0).then().statusCode(400);

        assertThat(balance()).isEqualTo(150);
    }

    @Test
    void testClientCannotSpendAnotherClientsPoints() {
        asClient(UUID.randomUUID())
                .contentType(ContentType.JSON)
                .body(operation(UUID.randomUUID(), 60))
                .when().post("/clients/{clientId}/points/spend", clientId)
                .then()
                .statusCode(403);

        assertThat(balance()).isEqualTo(150);
    }

    @Test
    void testClientCannotEarnPointsForAnotherClient() {
        asClient(UUID.randomUUID())
                .contentType(ContentType.JSON)
                .body(operation(UUID.randomUUID(), 12))
                .when().post("/clients/{clientId}/points/earn", clientId)
                .then()
                .statusCode(403);

        assertThat(balance()).isEqualTo(150);
        assertThat(transactions()).isEmpty();
    }

    @Test
    void testSpendPointsWithoutAccountReturnsNotFound() {
        UUID clientWithoutAccount = UUID.randomUUID();

        spend(clientWithoutAccount, UUID.randomUUID(), 60).then().statusCode(404);

        assertThat(transactions()).isEmpty();
    }

    @Test
    void testEarnPointsWithoutAccountOpensAccount() {
        UUID clientWithoutAccount = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();

        asClient(clientWithoutAccount)
                .contentType(ContentType.JSON)
                .body(operation(orderId, 12))
                .when().post("/clients/{clientId}/points/earn", clientWithoutAccount)
                .then()
                .statusCode(204);

        LoyaltyAccountEntity account = loyaltyAccountRepository.findByClientId(clientWithoutAccount).orElseThrow();
        assertThat(account.getPointsBalance()).isEqualTo(12);
        assertThat(account.getCityId()).isEqualTo(CITY_ID);
        assertThat(account.getQrCode()).isNotBlank();
        List<Object[]> transactions = transactions();
        assertThat(transactions).hasSize(1);
        assertThat(transactions.getFirst()).containsExactly("EARN", 12, orderId, SHOP_ID);
    }

    @Test
    void testEarnPointsCreditsBalanceOncePerOrder() {
        UUID orderId = UUID.randomUUID();

        for (int i = 0; i < 2; i++) {
            asClient(clientId)
                    .contentType(ContentType.JSON)
                    .body(operation(orderId, 12))
                    .when().post("/clients/{clientId}/points/earn", clientId)
                    .then()
                    .statusCode(204);
        }

        assertThat(balance()).isEqualTo(162);
        List<Object[]> transactions = transactions();
        assertThat(transactions).hasSize(1);
        assertThat(transactions.getFirst()).containsExactly("EARN", 12, orderId, SHOP_ID);
    }

    private io.restassured.response.Response spend(UUID client, UUID orderId, int points) {
        return asClient(client)
                .contentType(ContentType.JSON)
                .body(operation(orderId, points))
                .when().post("/clients/{clientId}/points/spend", client);
    }

    private static Map<String, Object> operation(UUID orderId, int points) {
        return Map.of("shopId", SHOP_ID.toString(), "orderId", orderId.toString(), "points", points);
    }

    private int balance() {
        return loyaltyAccountRepository.findByClientId(clientId).orElseThrow().getPointsBalance();
    }

    /** Type, points, commande et commerce de chaque mouvement (le type est chargé paresseusement). */
    private List<Object[]> transactions() {
        return transactionTemplate.execute(status -> pointsTransactionRepository.findAll().stream()
                .map(t -> new Object[]{t.getTransactionType().getName(), t.getPoints(), t.getOrderId(), t.getShopId()})
                .toList());
    }

    private io.restassured.specification.RequestSpecification asClient(UUID client) {
        String token = Jwts.builder()
                .subject("client@test.fr")
                .claim("userId", UUID.randomUUID().toString())
                .claim("clientId", client.toString())
                .claim("cityId", CITY_ID.toString())
                .claim("role", "CLIENT")
                .signWith(jwtKey)
                .compact();
        return given().header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }
}
