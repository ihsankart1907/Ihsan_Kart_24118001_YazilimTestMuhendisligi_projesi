package com.qa.booker.client;

import com.qa.booker.config.ConfigManager;
import com.qa.booker.model.AuthRequest;
import com.qa.booker.spec.SpecFactory;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * Kimlik dogrulama ve token uretimi icin /auth endpoint istemcisi (Service Object Pattern).
 */
public class AuthClient {

    private static final String AUTH_PATH = "/auth";

    public Response createToken(AuthRequest authRequest) {
        return given()
                .spec(SpecFactory.baseRequestSpec())
                .body(authRequest)
        .when()
                .post(AUTH_PATH);
    }

    public String getValidToken() {
        AuthRequest credentials = new AuthRequest(
                ConfigManager.getAuthUsername(),
                ConfigManager.getAuthPassword()
        );
        return createToken(credentials)
                .then()
                .statusCode(200)
                .extract()
                .path("token");
    }
}
