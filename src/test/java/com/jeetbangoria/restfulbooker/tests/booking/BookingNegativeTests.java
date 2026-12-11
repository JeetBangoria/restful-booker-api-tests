package com.jeetbangoria.restfulbooker.tests.booking;

import com.jeetbangoria.restfulbooker.specs.SpecFactory;
import com.jeetbangoria.restfulbooker.testdata.BookingTestData;
import com.jeetbangoria.restfulbooker.tests.BaseTest;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

/**
 * Negative and authorization paths for the booking endpoints.
 */
public class BookingNegativeTests extends BaseTest {

    /** Far beyond the id range the demo API hands out. */
    private static final int NON_EXISTENT_ID = 99_999_999;

    @Test(groups = "regression")
    public void gettingAMissingBookingReturns404() {
        bookingClient.getById(NON_EXISTENT_ID)
                .then()
                .statusCode(404);
    }

    @Test(groups = "regression")
    public void updatingWithoutATokenIsForbidden() {
        int id = createBooking(BookingTestData.aValidBooking()).getBookingid();

        bookingClient.updateUnauthenticated(id, BookingTestData.aValidBooking())
                .then()
                .statusCode(403);

        // The booking must be untouched.
        bookingClient.getById(id)
                .then()
                .statusCode(200)
                .body("firstname", equalTo("Ada"));
    }

    @Test(groups = "regression")
    public void deletingWithoutATokenIsForbidden() {
        int id = createBooking(BookingTestData.aValidBooking()).getBookingid();

        bookingClient.deleteUnauthenticated(id)
                .then()
                .statusCode(403);

        bookingClient.getById(id)
                .then()
                .statusCode(200);
    }

    @Test(groups = "regression")
    public void updatingAMissingBookingIsNotAllowed() {
        bookingClient.update(NON_EXISTENT_ID, BookingTestData.aValidBooking(), token())
                .then()
                .statusCode(405);
    }

    @Test(groups = "regression")
    public void deletingAMissingBookingIsNotAllowed() {
        bookingClient.delete(NON_EXISTENT_ID, token())
                .then()
                .statusCode(405);
    }

    @Test(groups = "regression")
    public void creatingWithAnEmptyPayloadIsRejected() {
        // The API answers malformed create payloads with a 500 rather than a 4xx;
        // this pins the behavior so a silent change of contract gets caught.
        given(SpecFactory.jsonRequest())
                .when()
                .post("/booking")
                .then()
                .statusCode(500);
    }
}
