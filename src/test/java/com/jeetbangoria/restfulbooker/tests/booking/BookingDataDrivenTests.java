package com.jeetbangoria.restfulbooker.tests.booking;

import com.jeetbangoria.restfulbooker.model.Booking;
import com.jeetbangoria.restfulbooker.model.BookingDates;
import com.jeetbangoria.restfulbooker.tests.BaseTest;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

/**
 * Data-driven round-trip tests: create a booking, read it back, compare field by field.
 */
public class BookingDataDrivenTests extends BaseTest {

    @DataProvider(name = "bookingVariations")
    public Object[][] bookingVariations() {
        return new Object[][] {
                // baseline
                {new Booking("Ada", "Lovelace", 150, true,
                        new BookingDates("2026-01-10", "2026-01-15"), "Breakfast")},
                // zero price, empty additional needs
                {new Booking("Alan", "Turing", 0, false,
                        new BookingDates("2026-02-01", "2026-02-02"), "")},
                // unicode names, large price
                {new Booking("José", "García", 999999, true,
                        new BookingDates("2026-12-24", "2026-12-31"), "Crib")},
                // single-character names, single-night stay
                {new Booking("A", "B", 1, true,
                        new BookingDates("2026-05-05", "2026-05-06"), "None")},
        };
    }

    @Test(dataProvider = "bookingVariations", groups = "regression")
    public void bookingVariationsRoundTripUnchanged(Booking booking) {
        int id = createBooking(booking).getBookingid();

        Booking stored = bookingClient.getById(id)
                .then()
                .statusCode(200)
                .extract()
                .as(Booking.class);

        assertThat(stored.getFirstname(), equalTo(booking.getFirstname()));
        assertThat(stored.getLastname(), equalTo(booking.getLastname()));
        assertThat(stored.getTotalprice(), equalTo(booking.getTotalprice()));
        assertThat(stored.isDepositpaid(), equalTo(booking.isDepositpaid()));
        assertThat(stored.getBookingdates().getCheckin(), equalTo(booking.getBookingdates().getCheckin()));
        assertThat(stored.getBookingdates().getCheckout(), equalTo(booking.getBookingdates().getCheckout()));
        assertThat(stored.getAdditionalneeds(), equalTo(booking.getAdditionalneeds()));
    }
}
