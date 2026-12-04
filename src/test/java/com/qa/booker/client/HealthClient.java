package com.qa.booker.client;

import com.qa.booker.spec.SpecFactory;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * Servisin ayakta oldugunu kontrol eden /ping endpoint istemcisi.
 */
public class HealthClient {

    private static final String PING_PATH = "/ping";

    public Response ping() {
        return given()
                .spec(SpecFactory.baseRequestSpec())
        .when()
                .get(PING_PATH);
    }
}
