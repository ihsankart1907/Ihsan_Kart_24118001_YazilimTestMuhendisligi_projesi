package com.qa.booker.tests;

import com.qa.booker.base.BaseTest;
import com.qa.booker.config.ConfigManager;
import com.qa.booker.model.AuthRequest;
import com.qa.booker.model.AuthResponse;
import com.qa.booker.spec.SpecFactory;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * POST /auth endpoint'i icin pozitif ve negatif kimlik dogrulama regresyon testleri.
 */
@Tag("regression")
@Tag("auth")
@DisplayName("Kimlik Dogrulama (POST /auth) Testleri")
class AuthTest extends BaseTest {

    @Test
    @DisplayName("POST /auth - Gecerli kimlik bilgileri ile JSON body gonderildiginde token uretilmeli")
    void shouldCreateAuthTokenWithValidCredentials() {
        AuthRequest requestBody = new AuthRequest(
                ConfigManager.getAuthUsername(),
                ConfigManager.getAuthPassword()
        );

        Response response = authClient.createToken(requestBody);

        response.then()
                .spec(SpecFactory.jsonResponseSpec(200))
                .time(lessThan(ConfigManager.getMaxResponseTimeMs()), TimeUnit.MILLISECONDS)
                .body("token", not(emptyOrNullString()))
                .body(matchesJsonSchemaInClasspath("schemas/auth-response-schema.json"));

        AuthResponse authResponse = response.as(AuthResponse.class);
        assertAll("Auth response POJO kontrolleri",
                () -> assertNotNull(authResponse.getToken(), "Token null olmamali"),
                () -> assertFalse(authResponse.getToken().isBlank(), "Token bos olmamali"),
                () -> assertNull(authResponse.getReason(), "Basarili istekte hata sebebi donmemeli")
        );

        LOG.info("POST /auth basarili -> Token alindi, Sure: {} ms", response.getTime());
    }

    @Test
    @DisplayName("POST /auth - Hatali sifre ile istek atildiginda 'Bad credentials' mesaji donmeli")
    void shouldRejectInvalidCredentials() {
        AuthRequest invalidCredentials = new AuthRequest("admin", "wrong-password-123");

        Response response = authClient.createToken(invalidCredentials);

        response.then()
                .spec(SpecFactory.jsonResponseSpec(200))
                .time(lessThan(ConfigManager.getMaxResponseTimeMs()), TimeUnit.MILLISECONDS)
                .body("reason", equalTo("Bad credentials"))
                .body("token", nullValue());

        LOG.info("POST /auth negatif test basarili -> Reason: Bad credentials, Sure: {} ms", response.getTime());
    }
}
