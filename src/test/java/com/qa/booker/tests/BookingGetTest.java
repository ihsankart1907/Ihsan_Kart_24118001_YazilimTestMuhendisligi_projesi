package com.qa.booker.tests;

import com.qa.booker.base.BaseTest;
import com.qa.booker.config.ConfigManager;
import com.qa.booker.data.BookingDataFactory;
import com.qa.booker.model.Booking;
import com.qa.booker.model.BookingIdResponse;
import com.qa.booker.model.CreateBookingResponse;
import com.qa.booker.spec.SpecFactory;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.empty;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * GET /booking ve GET /booking/{id} endpoint'leri icin pozitif, filtreleme ve negatif regresyon testleri.
 */
@Tag("regression")
@Tag("get")
@DisplayName("Rezervasyon Okuma (GET /booking) Testleri")
class BookingGetTest extends BaseTest {

    private final List<Integer> createdBookingIds = new ArrayList<>();

    @AfterEach
    void tearDown() {
        for (Integer bookingId : createdBookingIds) {
            cleanupBooking(bookingId);
        }
        createdBookingIds.clear();
    }

    @Test
    @DisplayName("GET /booking - Tum rezervasyon ID listesi bos olmamali ve SLA suresi icinde donmeli")
    void shouldReturnAllBookingIds() {
        Response response = bookingClient.getAllBookingIds();

        response.then()
                .spec(SpecFactory.jsonResponseSpec(200))
                .time(lessThan(ConfigManager.getMaxResponseTimeMs()), TimeUnit.MILLISECONDS)
                .body("$", not(empty()))
                .body("bookingid", everyItem(greaterThan(0)));

        List<BookingIdResponse> bookingIds = response.jsonPath().getList("$", BookingIdResponse.class);
        assertFalse(bookingIds.isEmpty(), "Rezervasyon listesi bos olmamali");

        LOG.info("GET /booking basarili -> Toplam kayit: {}, Sure: {} ms",
                bookingIds.size(),
                response.getTime());
    }

    @Test
    @DisplayName("GET /booking/{id} - Belirli bir rezervasyonun detaylari ve JSON semasi dogrulanmali")
    void shouldReturnBookingDetailsById() {
        Booking expectedBooking = BookingDataFactory.createDefaultBooking();
        CreateBookingResponse created = bookingClient.createBooking(expectedBooking)
                .then()
                .spec(SpecFactory.jsonResponseSpec(200))
                .extract()
                .as(CreateBookingResponse.class);
        createdBookingIds.add(created.getBookingid());

        Response response = bookingClient.getBookingById(created.getBookingid());

        response.then()
                .spec(SpecFactory.jsonResponseSpec(200))
                .time(lessThan(ConfigManager.getMaxResponseTimeMs()), TimeUnit.MILLISECONDS)
                .body("firstname", equalTo(expectedBooking.getFirstname()))
                .body("lastname", equalTo(expectedBooking.getLastname()))
                .body("totalprice", equalTo(expectedBooking.getTotalprice()))
                .body("depositpaid", equalTo(expectedBooking.getDepositpaid()))
                .body("bookingdates.checkin", equalTo(expectedBooking.getBookingdates().getCheckin()))
                .body("bookingdates.checkout", equalTo(expectedBooking.getBookingdates().getCheckout()))
                .body("additionalneeds", equalTo(expectedBooking.getAdditionalneeds()))
                .body(matchesJsonSchemaInClasspath("schemas/booking-schema.json"));

        Booking actualBooking = response.as(Booking.class);
        assertEquals(expectedBooking, actualBooking, "Donen Booking POJO nesnesi olusturulan kayitla birebir eslesmeli");

        LOG.info("GET /booking/{} basarili -> Sure: {} ms", created.getBookingid(), response.getTime());
    }

    @Test
    @DisplayName("GET /booking?firstname&lastname - Query parametreleri ile rezervasyon filtrelenebilmeli")
    void shouldFilterBookingsByFirstAndLastName() {
        Booking booking = BookingDataFactory.createDefaultBooking();
        int bookingId = bookingClient.createBooking(booking)
                .then()
                .spec(SpecFactory.jsonResponseSpec(200))
                .extract()
                .path("bookingid");
        createdBookingIds.add(bookingId);

        Map<String, String> queryParams = Map.of(
                "firstname", booking.getFirstname(),
                "lastname", booking.getLastname()
        );

        Response response = bookingClient.getBookingIdsByQuery(queryParams);

        response.then()
                .spec(SpecFactory.jsonResponseSpec(200))
                .time(lessThan(ConfigManager.getMaxResponseTimeMs()), TimeUnit.MILLISECONDS)
                .body("bookingid", hasItem(bookingId));

        LOG.info("GET /booking filtreleme basarili -> bookingId={} bulundu, Sure: {} ms",
                bookingId,
                response.getTime());
    }

    @Test
    @DisplayName("GET /booking/{id} - Olmayan bir rezervasyon ID'si icin 404 Not Found donmeli (Negatif Test)")
    void shouldReturnNotFoundForNonExistentBookingId() {
        int nonExistentBookingId = 999_999_999;

        Response response = bookingClient.getBookingById(nonExistentBookingId);

        response.then()
                .spec(SpecFactory.responseSpec(404))
                .time(lessThan(ConfigManager.getMaxResponseTimeMs()), TimeUnit.MILLISECONDS)
                .body(equalTo("Not Found"));

        assertAll("404 Negatif Yanit Kontrolleri",
                () -> assertEquals(404, response.getStatusCode()),
                () -> assertEquals("Not Found", response.getBody().asString())
        );

        LOG.info("GET /booking/{} negatif test basarili -> 404 Not Found, Sure: {} ms",
                nonExistentBookingId,
                response.getTime());
    }
}
