package com.qa.booker.base;

import com.qa.booker.client.AuthClient;
import com.qa.booker.client.BookingClient;
import com.qa.booker.client.HealthClient;
import com.qa.booker.config.ConfigManager;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;

/**
 * Tum API regresyon test siniflarinin kalitim aldigi temel test sinifi.
 * Rest Assured global loglama ayarlarini, ortak servis istemcilerini ve test temizlik yardimcilarini saglar.
 */
public abstract class BaseTest {

    static {
        // Rest Assured HTTPBuilder'in Turkce locale (I -> ı) donusumu nedeniyle 4xx/5xx yanitlarda
        // HttpResponseException firlatmasini onlemek icin test JVM locale'i sabitlenir.
        Locale.setDefault(Locale.ENGLISH);
    }

    protected static final Logger LOG = LoggerFactory.getLogger(BaseTest.class);

    protected static HealthClient healthClient;
    protected static AuthClient authClient;
    protected static BookingClient bookingClient;

    @BeforeAll
    static void globalSetup() {
        RestAssured.baseURI = ConfigManager.getBaseUrl();
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

        healthClient = new HealthClient();
        authClient = new AuthClient();
        bookingClient = new BookingClient();

        LOG.info("Test ortami hazir -> Base URL: {} | Maksimum SLA Suresi: {} ms",
                ConfigManager.getBaseUrl(),
                ConfigManager.getMaxResponseTimeMs());
    }

    /**
     * Test sirasinda olusturulan rezervasyonu test sonunda guvenli sekilde silerek veri izolasyonu saglar.
     */
    protected void cleanupBooking(Integer bookingId) {
        if (bookingId == null) {
            return;
        }
        try {
            String token = authClient.getValidToken();
            int status = bookingClient.deleteBooking(bookingId, token).getStatusCode();
            LOG.info("Test verisi temizlendi -> bookingId={} (HTTP {})", bookingId, status);
        } catch (Exception e) {
            LOG.warn("Test verisi temizlenirken uyari olustu (bookingId={}): {}", bookingId, e.getMessage());
        }
    }
}
