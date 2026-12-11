package com.jeetbangoria.restfulbooker.tests.booking;

import com.jeetbangoria.restfulbooker.config.ConfigManager;
import com.jeetbangoria.restfulbooker.model.Booking;
import com.jeetbangoria.restfulbooker.model.BookingDates;
import com.jeetbangoria.restfulbooker.testdata.BookingTestData;
import com.jeetbangoria.restfulbooker.tests.BaseTest;
import org.testng.annotations.Test;

import java.util.Map;

import static org.hamcrest.Matchers.equalTo;

/**
 * Positive path for {@code PUT} and {@code PATCH /booking/{id}}.
 */
public class UpdateBookingTests extends BaseTest {

    @Test(groups = "regression")
    public void fullUpdateReplacesTheBooking() {
        int id = createBooking(BookingTestData.aValidBooking()).getBookingid();
        Booking replacement = new Booking("Grace", "Hopper", 320, false,
                new BookingDates("2026-04-01", "2026-04-10"), "Late checkout");

        bookingClient.update(id, replacement, token())
                .then()
                .statusCode(200)
                .body("firstname", equalTo(replacement.getFirstname()))
                .body("lastname", equalTo(replacement.getLastname()))
                .body("totalprice", equalTo(replacement.getTotalprice()))
                .body("depositpaid", equalTo(replacement.isDepositpaid()))
                .body("bookingdates.checkin", equalTo(replacement.getBookingdates().getCheckin()))
                .body("bookingdates.checkout", equalTo(replacement.getBookingdates().getCheckout()))
                .body("additionalneeds", equalTo(replacement.getAdditionalneeds()));

        bookingClient.getById(id)
                .then()
                .statusCode(200)
                .body("firstname", equalTo(replacement.getFirstname()));
    }

    @Test(groups = "regression")
    public void partialUpdateOnlyChangesTheNamedFields() {
        Booking booking = BookingTestData.aValidBooking();
        int id = createBooking(booking).getBookingid();

        bookingClient.partialUpdate(id, Map.of("firstname", "Patched", "totalprice", 999), token())
                .then()
                .statusCode(200)
                .body("firstname", equalTo("Patched"))
                .body("totalprice", equalTo(999));

        bookingClient.getById(id)
                .then()
                .statusCode(200)
                .body("firstname", equalTo("Patched"))
                .body("totalprice", equalTo(999))
                .body("lastname", equalTo(booking.getLastname()));
    }

    @Test(groups = "regression")
    public void updateWithBasicAuthIsAccepted() {
        int id = createBooking(BookingTestData.aValidBooking()).getBookingid();
        Booking replacement = BookingTestData.aValidBooking();
        replacement.setFirstname("BasicAuth");

        bookingClient.updateWithBasicAuth(id, replacement, ConfigManager.username(), ConfigManager.password())
                .then()
                .statusCode(200)
                .body("firstname", equalTo("BasicAuth"));
    }
}
