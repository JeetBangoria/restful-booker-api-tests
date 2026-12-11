package com.jeetbangoria.restfulbooker.tests.booking;

import com.jeetbangoria.restfulbooker.model.Booking;
import com.jeetbangoria.restfulbooker.model.BookingResponse;
import com.jeetbangoria.restfulbooker.testdata.BookingTestData;
import com.jeetbangoria.restfulbooker.tests.BaseTest;
import org.testng.annotations.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;

/**
 * Positive path for {@code POST /booking}.
 */
public class CreateBookingTests extends BaseTest {

    @Test(groups = "regression")
    public void createdBookingEchoesPayload() {
        Booking booking = BookingTestData.aValidBooking();

        BookingResponse created = createBooking(booking);

        assertThat(created.getBookingid(), greaterThan(0));
        Booking stored = created.getBooking();
        assertThat(stored.getFirstname(), equalTo(booking.getFirstname()));
        assertThat(stored.getLastname(), equalTo(booking.getLastname()));
        assertThat(stored.getTotalprice(), equalTo(booking.getTotalprice()));
        assertThat(stored.isDepositpaid(), equalTo(booking.isDepositpaid()));
        assertThat(stored.getBookingdates().getCheckin(), equalTo(booking.getBookingdates().getCheckin()));
        assertThat(stored.getBookingdates().getCheckout(), equalTo(booking.getBookingdates().getCheckout()));
        assertThat(stored.getAdditionalneeds(), equalTo(booking.getAdditionalneeds()));
    }

    @Test(groups = "regression")
    public void createdBookingCanBeRetrieved() {
        Booking booking = BookingTestData.aValidBooking();
        int id = createBooking(booking).getBookingid();

        bookingClient.getById(id)
                .then()
                .statusCode(200)
                .body("firstname", equalTo(booking.getFirstname()))
                .body("lastname", equalTo(booking.getLastname()))
                .body("totalprice", equalTo(booking.getTotalprice()))
                .body("depositpaid", equalTo(booking.isDepositpaid()))
                .body("bookingdates.checkin", equalTo(booking.getBookingdates().getCheckin()))
                .body("bookingdates.checkout", equalTo(booking.getBookingdates().getCheckout()))
                .body("additionalneeds", equalTo(booking.getAdditionalneeds()));
    }
}
