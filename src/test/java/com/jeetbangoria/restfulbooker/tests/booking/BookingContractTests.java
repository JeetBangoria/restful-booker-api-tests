package com.jeetbangoria.restfulbooker.tests.booking;

import com.jeetbangoria.restfulbooker.model.Booking;
import com.jeetbangoria.restfulbooker.testdata.BookingTestData;
import com.jeetbangoria.restfulbooker.tests.BaseTest;
import org.testng.annotations.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

/**
 * Contract tests: responses must keep matching the published JSON schemas.
 */
public class BookingContractTests extends BaseTest {

    @Test(groups = "regression")
    public void getBookingMatchesSchema() {
        Booking booking = BookingTestData.aValidBooking();
        int id = createBooking(booking).getBookingid();

        bookingClient.getById(id)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schema/booking-schema.json"));
    }

    @Test(groups = "regression")
    public void createBookingResponseMatchesSchema() {
        int id = bookingClient.create(BookingTestData.aValidBooking())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schema/create-booking-response-schema.json"))
                .extract()
                .path("bookingid");
        registerForCleanup(id);
    }
}
