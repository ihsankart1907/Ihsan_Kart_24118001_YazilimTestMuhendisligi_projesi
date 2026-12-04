package com.qa.booker.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * POST /booking cevabinda donen yeni rezervasyon ID'si ve rezervasyon detaylarini temsil eder.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateBookingResponse {

    private Integer bookingid;
    private Booking booking;

    public CreateBookingResponse() {
    }

    public Integer getBookingid() {
        return bookingid;
    }

    public void setBookingid(Integer bookingid) {
        this.bookingid = bookingid;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }
}
