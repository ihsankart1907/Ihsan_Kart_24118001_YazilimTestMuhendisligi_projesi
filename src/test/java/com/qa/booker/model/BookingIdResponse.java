package com.qa.booker.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * GET /booking listeleme endpoint'inden donen her bir rezervasyon ID kaydini temsil eder.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookingIdResponse {

    private Integer bookingid;

    public BookingIdResponse() {
    }

    public Integer getBookingid() {
        return bookingid;
    }

    public void setBookingid(Integer bookingid) {
        this.bookingid = bookingid;
    }
}
