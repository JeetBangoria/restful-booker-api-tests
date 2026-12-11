package com.jeetbangoria.restfulbooker.tests.booking;

import com.jeetbangoria.restfulbooker.testdata.BookingTestData;
import com.jeetbangoria.restfulbooker.tests.BaseTest;
import org.testng.annotations.Test;

/**
 * Positive path for {@code DELETE /booking/{id}}.
 */
public class DeleteBookingTests extends BaseTest {

    @Test(groups = "regression")
    public void deletedBookingIsGone() {
        int id = createBooking(BookingTestData.aValidBooking()).getBookingid();

        bookingClient.delete(id, token())
                .then()
                .statusCode(201);

        bookingClient.getById(id)
                .then()
                .statusCode(404);
    }
}
