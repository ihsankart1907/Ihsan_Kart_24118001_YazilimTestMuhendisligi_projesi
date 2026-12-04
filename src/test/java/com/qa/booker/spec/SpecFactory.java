package com.qa.booker.spec;

import com.qa.booker.config.ConfigManager;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import java.util.concurrent.TimeUnit;

import static org.hamcrest.Matchers.lessThan;

/**
 * Tum testlerde tekrar kullanilan RequestSpecification ve ResponseSpecification
 * nesnelerini merkezi olarak olusturan fabrika sinifi.
 */
public final class SpecFactory {

    private SpecFactory() {
    }

    /**
     * Ortak base URI, JSON Content-Type ve Accept basliklarini iceren temel istek spesifikasyonu.
     */
    public static RequestSpecification baseRequestSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigManager.getBaseUrl())
                .setContentType(ContentType.JSON)
                .addHeader("Accept", "application/json")
                .build();
    }

    /**
     * Cookie uzerinden yetkilendirme (token) gerektiren PUT, PATCH ve DELETE istekleri icin spesifikasyon.
     */
    public static RequestSpecification authenticatedRequestSpec(String token) {
        return new RequestSpecBuilder()
                .addRequestSpecification(baseRequestSpec())
                .addCookie("token", token)
                .build();
    }

    /**
     * Beklenen HTTP status kodunu ve maksimum cevap suresi (SLA) esigini dogrulayan yanit spesifikasyonu.
     */
    public static ResponseSpecification responseSpec(int expectedStatusCode) {
        return new ResponseSpecBuilder()
                .expectStatusCode(expectedStatusCode)
                .expectResponseTime(lessThan(ConfigManager.getMaxResponseTimeMs()), TimeUnit.MILLISECONDS)
                .build();
    }

    /**
     * Status kodu, SLA cevap suresi ve JSON Content-Type kontrolunu birlikte yapan yanit spesifikasyonu.
     */
    public static ResponseSpecification jsonResponseSpec(int expectedStatusCode) {
        return new ResponseSpecBuilder()
                .expectStatusCode(expectedStatusCode)
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(ConfigManager.getMaxResponseTimeMs()), TimeUnit.MILLISECONDS)
                .build();
    }
}
