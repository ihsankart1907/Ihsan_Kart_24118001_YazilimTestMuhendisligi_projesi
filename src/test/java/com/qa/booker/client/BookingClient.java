package com.qa.booker.client;

import com.qa.booker.model.Booking;
import com.qa.booker.spec.SpecFactory;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * /booking endpoint'i uzerindeki tum CRUD operasyonlarini kapsulleyen servis istemcisi.
 */
public class BookingClient {

    private static final String BOOKING_PATH = "/booking";
    private static final String BOOKING_BY_ID_PATH = "/booking/{id}";

    public Response getAllBookingIds() {
        return given()
                .spec(SpecFactory.baseRequestSpec())
        .when()
                .get(BOOKING_PATH);
    }

    public Response getBookingIdsByQuery(Map<String, ?> queryParams) {
        return given()
                .spec(SpecFactory.baseRequestSpec())
                .queryParams(queryParams)
        .when()
                .get(BOOKING_PATH);
    }

    public Response getBookingById(int bookingId) {
        return given()
                .spec(SpecFactory.baseRequestSpec())
                .pathParam("id", bookingId)
        .when()
                .get(BOOKING_BY_ID_PATH);
    }

    public Response createBooking(Booking booking) {
        return given()
                .spec(SpecFactory.baseRequestSpec())
                .body(booking)
        .when()
                .post(BOOKING_PATH);
    }

    public Response updateBooking(int bookingId, Booking updatedBooking, String token) {
        return given()
                .spec(SpecFactory.authenticatedRequestSpec(token))
                .pathParam("id", bookingId)
                .body(updatedBooking)
        .when()
                .put(BOOKING_BY_ID_PATH);
    }

    public Response partialUpdateBooking(int bookingId, Map<String, Object> partialPayload, String token) {
        return given()
                .spec(SpecFactory.authenticatedRequestSpec(token))
                .pathParam("id", bookingId)
                .body(partialPayload)
        .when()
                .patch(BOOKING_BY_ID_PATH);
    }

    public Response deleteBooking(int bookingId, String token) {
        return given()
                .spec(SpecFactory.authenticatedRequestSpec(token))
                .pathParam("id", bookingId)
        .when()
                .delete(BOOKING_BY_ID_PATH);
    }

    public Response deleteBookingWithoutAuth(int bookingId) {
        return given()
                .spec(SpecFactory.baseRequestSpec())
                .pathParam("id", bookingId)
        .when()
                .delete(BOOKING_BY_ID_PATH);
    }
}
