package com.qa.booker.tests;

import com.qa.booker.base.BaseTest;
import com.qa.booker.config.ConfigManager;
import com.qa.booker.spec.SpecFactory;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThan;

/**
 * Servisin ayakta oldugunu ve SLA suresi icinde cevap verdigini dogrulayan Smoke Test sinifi.
 */
@Tag("smoke")
@Tag("regression")
@DisplayName("Health Check (GET /ping) Testleri")
class HealthCheckTest extends BaseTest {

    @Test
    @DisplayName("GET /ping - Servis ayakta olmali, 201 Created donmeli ve SLA suresi icinde cevap vermeli")
    void shouldReturnCreatedWhenServiceIsHealthy() {
        Response response = healthClient.ping();

        response.then()
                .spec(SpecFactory.responseSpec(201))
                .body(equalTo("Created"))
                .time(lessThan(ConfigManager.getMaxResponseTimeMs()), TimeUnit.MILLISECONDS);

        LOG.info("GET /ping basarili -> Status: {}, Sure: {} ms",
                response.getStatusCode(),
                response.getTime());
    }
}
