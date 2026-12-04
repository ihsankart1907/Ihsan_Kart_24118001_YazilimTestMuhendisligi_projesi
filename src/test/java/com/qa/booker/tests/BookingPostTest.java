package com.qa.booker.tests;

import com.qa.booker.base.BaseTest;
import com.qa.booker.config.ConfigManager;
import com.qa.booker.data.BookingDataFactory;
import com.qa.booker.model.Booking;
import com.qa.booker.model.CreateBookingResponse;
import com.qa.booker.spec.SpecFactory;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * POST /booking endpoint'i icin JSON request body, schema validation ve veri odakli (data-driven) testler.
 */
@Tag("regression")
@Tag("post")
@DisplayName("Rezervasyon Olusturma (POST /booking) Testleri")
class BookingPostTest extends BaseTest {

    private final List<Integer> createdBookingIds = new ArrayList<>();

    @AfterEach
    void tearDown() {
        for (Integer bookingId : createdBookingIds) {
            cleanupBooking(bookingId);
        }
        createdBookingIds.clear();
    }

    @Test
    @DisplayName("POST /booking - Gecerli JSON request body ile yeni rezervasyon olusturulmali ve dogrulanmali")
    void shouldCreateBookingWithValidJsonRequestBody() {
        Booking requestPayload = BookingDataFactory.createDefaultBooking();

        Response response = bookingClient.createBooking(requestPayload);

        response.then()
                .spec(SpecFactory.jsonResponseSpec(200))
                .time(lessThan(ConfigManager.getMaxResponseTimeMs()), TimeUnit.MILLISECONDS)
                .body("bookingid", notNullValue())
                .body("bookingid", greaterThan(0))
                .body("booking.firstname", equalTo(requestPayload.getFirstname()))
                .body("booking.lastname", equalTo(requestPayload.getLastname()))
                .body("booking.totalprice", equalTo(requestPayload.getTotalprice()))
                .body("booking.depositpaid", equalTo(requestPayload.getDepositpaid()))
                .body("booking.bookingdates.checkin", equalTo(requestPayload.getBookingdates().getCheckin()))
                .body("booking.bookingdates.checkout", equalTo(requestPayload.getBookingdates().getCheckout()))
                .body("booking.additionalneeds", equalTo(requestPayload.getAdditionalneeds()))
                .body(matchesJsonSchemaInClasspath("schemas/create-booking-response-schema.json"));

        CreateBookingResponse created = response.as(CreateBookingResponse.class);
        createdBookingIds.add(created.getBookingid());

        assertAll("POJO Deserialization Kontrolleri",
                () -> assertNotNull(created.getBookingid(), "bookingid null olmamali"),
                () -> assertTrue(created.getBookingid() > 0, "bookingid pozitif olmali"),
                () -> assertEquals(requestPayload, created.getBooking(), "Olusturulan booking verisi gonderilen payload ile eslesmeli")
        );

        LOG.info("POST /booking basarili -> Yeni bookingId={}, Sure: {} ms",
                created.getBookingid(),
                response.getTime());
    }

    @ParameterizedTest(name = "Veri Seti #{index}: {0} {1} - Fiyat: {2} - Depozito: {3}")
    @CsvSource({
            "Elif, Demir, 320, true, 2026-08-01, 2026-08-05, Kahvalti",
            "Can, Ozturk, 950, false, 2026-09-10, 2026-09-15, Ekstra Yatak",
            "Zeynep, Aydin, 1200, true, 2026-10-03, 2026-10-08, Spa ve Otopark"
    })
    @DisplayName("POST /booking - Farkli veri setleri ile parametreli (Data-Driven) rezervasyon olusturma")
    void shouldCreateBookingsForMultipleDataSets(String firstName,
                                                 String lastName,
                                                 int totalPrice,
                                                 boolean depositPaid,
                                                 String checkin,
                                                 String checkout,
                                                 String additionalNeeds) {
        Booking requestPayload = BookingDataFactory.createBooking(
                firstName, lastName, totalPrice, depositPaid, checkin, checkout, additionalNeeds
        );

        Response response = bookingClient.createBooking(requestPayload);

        response.then()
                .spec(SpecFactory.jsonResponseSpec(200))
                .time(lessThan(ConfigManager.getMaxResponseTimeMs()), TimeUnit.MILLISECONDS)
                .body("bookingid", greaterThan(0))
                .body("booking.firstname", equalTo(firstName))
                .body("booking.lastname", equalTo(lastName))
                .body("booking.totalprice", equalTo(totalPrice))
                .body("booking.depositpaid", equalTo(depositPaid))
                .body("booking.bookingdates.checkin", equalTo(checkin))
                .body("booking.bookingdates.checkout", equalTo(checkout))
                .body("booking.additionalneeds", equalTo(additionalNeeds));

        Integer createdId = response.path("bookingid");
        createdBookingIds.add(createdId);

        LOG.info("Data-driven POST /booking basarili -> bookingId={}, Misafir={} {}, Sure: {} ms",
                createdId, firstName, lastName, response.getTime());
    }
}
