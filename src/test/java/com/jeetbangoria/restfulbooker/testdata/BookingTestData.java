package com.jeetbangoria.restfulbooker.testdata;

import com.jeetbangoria.restfulbooker.model.Booking;
import com.jeetbangoria.restfulbooker.model.BookingDates;

import java.util.UUID;

/**
 * Factory methods for booking payloads.
 */
public final class BookingTestData {

    private BookingTestData() {
    }

    public static Booking aValidBooking() {
        return new Booking("Ada", "Lovelace", 150, true,
                new BookingDates("2026-01-10", "2026-01-15"), "Breakfast");
    }

    /**
     * Booking with a unique first name so filtered searches can assert on exactly one hit
     * even though the demo API is shared with the rest of the world.
     */
    public static Booking aUniquelyNamedBooking() {
        Booking booking = aValidBooking();
        booking.setFirstname("Test-" + UUID.randomUUID().toString().substring(0, 8));
        return booking;
    }
}
