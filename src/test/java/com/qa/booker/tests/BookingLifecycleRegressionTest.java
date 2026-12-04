package com.qa.booker.tests;

import com.qa.booker.base.BaseTest;
import com.qa.booker.config.ConfigManager;
import com.qa.booker.data.BookingDataFactory;
import com.qa.booker.model.Booking;
import com.qa.booker.model.CreateBookingResponse;
import com.qa.booker.spec.SpecFactory;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.lessThan;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Uctan Uca (End-to-End) Otomatik Regresyon CRUD Yasam Dongusu Testi:
 * POST (Olustur) -> GET (Oku) -> PUT (Tam Guncelle) -> PATCH (Kismi Guncelle)
 * -> DELETE (Yetkisiz 403 Kontrolu) -> DELETE (Yetkili Sil) -> GET (404 Dogrulama)
 */
@Tag("regression")
@Tag("e2e")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Uctan Uca Rezervasyon CRUD Regresyon Yasam Dongusu")
class BookingLifecycleRegressionTest extends BaseTest {

    private String authToken;
    private Integer bookingId;
    private Booking initialBooking;
    private Booking updatedBooking;
    private boolean deletedInTest;

    @BeforeAll
    void initLifecycleData() {
        authToken = authClient.getValidToken();
        assertNotNull(authToken, "Regresyon akisi icin gecerli auth token alinmali");
        initialBooking = BookingDataFactory.createDefaultBooking();
        updatedBooking = BookingDataFactory.createUpdatedBooking();
    }

    @AfterAll
    void ensureCleanup() {
        if (!deletedInTest && bookingId != null) {
            cleanupBooking(bookingId);
        }
    }

    @Test
    @Order(1)
    @DisplayName("Adim 1: POST /booking - Yeni rezervasyon olusturulur")
    void step1CreateBooking() {
        Response response = bookingClient.createBooking(initialBooking);

        response.then()
                .spec(SpecFactory.jsonResponseSpec(200))
                .time(lessThan(ConfigManager.getMaxResponseTimeMs()), TimeUnit.MILLISECONDS)
                .body("bookingid", greaterThan(0))
                .body("booking.firstname", equalTo(initialBooking.getFirstname()))
                .body(matchesJsonSchemaInClasspath("schemas/create-booking-response-schema.json"));

        CreateBookingResponse created = response.as(CreateBookingResponse.class);
        bookingId = created.getBookingid();

        assertEquals(initialBooking, created.getBooking());
        LOG.info("[E2E Adim 1] Rezervasyon olusturuldu -> bookingId={}, Sure: {} ms",
                bookingId, response.getTime());
    }

    @Test
    @Order(2)
    @DisplayName("Adim 2: GET /booking/{id} - Olusturulan rezervasyon sistemden geri okunur")
    void step2GetCreatedBooking() {
        assertNotNull(bookingId, "Onceki adimda bookingId olusturulmus olmali");

        Response response = bookingClient.getBookingById(bookingId);

        response.then()
                .spec(SpecFactory.jsonResponseSpec(200))
                .time(lessThan(ConfigManager.getMaxResponseTimeMs()), TimeUnit.MILLISECONDS)
                .body("firstname", equalTo(initialBooking.getFirstname()))
                .body("lastname", equalTo(initialBooking.getLastname()))
                .body("totalprice", equalTo(initialBooking.getTotalprice()))
                .body(matchesJsonSchemaInClasspath("schemas/booking-schema.json"));

        LOG.info("[E2E Adim 2] Rezervasyon dogrulandi -> bookingId={}, Sure: {} ms",
                bookingId, response.getTime());
    }

    @Test
    @Order(3)
    @DisplayName("Adim 3: PUT /booking/{id} - Token ile rezervasyonun tum alanlari guncellenir")
    void step3FullUpdateBooking() {
        assertNotNull(bookingId, "bookingId mevcut olmali");

        Response response = bookingClient.updateBooking(bookingId, updatedBooking, authToken);

        response.then()
                .spec(SpecFactory.jsonResponseSpec(200))
                .time(lessThan(ConfigManager.getMaxResponseTimeMs()), TimeUnit.MILLISECONDS)
                .body("firstname", equalTo(updatedBooking.getFirstname()))
                .body("lastname", equalTo(updatedBooking.getLastname()))
                .body("totalprice", equalTo(updatedBooking.getTotalprice()))
                .body("depositpaid", equalTo(updatedBooking.getDepositpaid()))
                .body("bookingdates.checkin", equalTo(updatedBooking.getBookingdates().getCheckin()))
                .body("bookingdates.checkout", equalTo(updatedBooking.getBookingdates().getCheckout()))
                .body("additionalneeds", equalTo(updatedBooking.getAdditionalneeds()))
                .body(matchesJsonSchemaInClasspath("schemas/booking-schema.json"));

        LOG.info("[E2E Adim 3] PUT guncellemesi basarili -> bookingId={}, Sure: {} ms",
                bookingId, response.getTime());
    }

    @Test
    @Order(4)
    @DisplayName("Adim 4: PATCH /booking/{id} - Yalnizca secili alanlar kismi olarak guncellenir")
    void step4PartialUpdateBooking() {
        assertNotNull(bookingId, "bookingId mevcut olmali");

        Map<String, Object> partialChanges = Map.of(
                "firstname", "Burak",
                "totalprice", 999
        );

        Response response = bookingClient.partialUpdateBooking(bookingId, partialChanges, authToken);

        response.then()
                .spec(SpecFactory.jsonResponseSpec(200))
                .time(lessThan(ConfigManager.getMaxResponseTimeMs()), TimeUnit.MILLISECONDS)
                .body("firstname", equalTo("Burak"))
                .body("totalprice", equalTo(999))
                .body("lastname", equalTo(updatedBooking.getLastname()))
                .body("additionalneeds", equalTo(updatedBooking.getAdditionalneeds()));

        LOG.info("[E2E Adim 4] PATCH kismi guncellemesi basarili -> bookingId={}, Sure: {} ms",
                bookingId, response.getTime());
    }

    @Test
    @Order(5)
    @DisplayName("Adim 5: DELETE /booking/{id} - Yetkisiz (tokensiz) silme istegi 403 Forbidden donmeli")
    void step5RejectUnauthorizedDelete() {
        assertNotNull(bookingId, "bookingId mevcut olmali");

        Response response = bookingClient.deleteBookingWithoutAuth(bookingId);

        response.then()
                .spec(SpecFactory.responseSpec(403))
                .time(lessThan(ConfigManager.getMaxResponseTimeMs()), TimeUnit.MILLISECONDS)
                .body(equalTo("Forbidden"));

        LOG.info("[E2E Adim 5] Yetkisiz silme engellendi -> HTTP 403, Sure: {} ms", response.getTime());
    }

    @Test
    @Order(6)
    @DisplayName("Adim 6: DELETE /booking/{id} - Yetkili silme basarili olmali ve sonraki GET 404 donmeli")
    void step6DeleteBookingAndVerifyRemoval() {
        assertNotNull(bookingId, "bookingId mevcut olmali");

        Response deleteResponse = bookingClient.deleteBooking(bookingId, authToken);
        deleteResponse.then()
                .spec(SpecFactory.responseSpec(201))
                .time(lessThan(ConfigManager.getMaxResponseTimeMs()), TimeUnit.MILLISECONDS)
                .body(equalTo("Created"));

        deletedInTest = true;

        Response verifyGetResponse = bookingClient.getBookingById(bookingId);
        verifyGetResponse.then()
                .spec(SpecFactory.responseSpec(404))
                .time(lessThan(ConfigManager.getMaxResponseTimeMs()), TimeUnit.MILLISECONDS)
                .body(equalTo("Not Found"));

        LOG.info("[E2E Adim 6] Rezervasyon silindi ve 404 ile dogrulandi -> bookingId={}", bookingId);
    }
}
