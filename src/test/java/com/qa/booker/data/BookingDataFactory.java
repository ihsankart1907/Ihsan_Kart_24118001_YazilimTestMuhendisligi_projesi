package com.qa.booker.data;

import com.qa.booker.model.Booking;
import com.qa.booker.model.BookingDates;

import java.util.UUID;

/**
 * Test izolasyonu ve okunabilirligi artirmak icin dinamik test verisi ureten fabrika sinifi.
 */
public final class BookingDataFactory {

    private BookingDataFactory() {
    }

    public static Booking createDefaultBooking() {
        String uniqueSuffix = UUID.randomUUID().toString().substring(0, 6);
        return new Booking(
                "Ahmet-" + uniqueSuffix,
                "Yilmaz",
                450,
                true,
                new BookingDates("2026-06-15", "2026-06-20"),
                "Kahvalti ve Havaalani Transferi"
        );
    }

    public static Booking createBooking(String firstName,
                                        String lastName,
                                        int totalPrice,
                                        boolean depositPaid,
                                        String checkin,
                                        String checkout,
                                        String additionalNeeds) {
        return new Booking(
                firstName,
                lastName,
                totalPrice,
                depositPaid,
                new BookingDates(checkin, checkout),
                additionalNeeds
        );
    }

    public static Booking createUpdatedBooking() {
        return new Booking(
                "Mehmet",
                "Kaya",
                780,
                false,
                new BookingDates("2026-07-01", "2026-07-10"),
                "Gec Cikis ve Deniz Manzarasi"
        );
    }
}
