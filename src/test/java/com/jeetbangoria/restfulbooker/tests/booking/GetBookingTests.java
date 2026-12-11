package com.jeetbangoria.restfulbooker.tests.booking;

import com.jeetbangoria.restfulbooker.model.Booking;
import com.jeetbangoria.restfulbooker.specs.SpecFactory;
import com.jeetbangoria.restfulbooker.testdata.BookingTestData;
import com.jeetbangoria.restfulbooker.tests.BaseTest;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;

/**
 * Positive path for reading bookings: list, by id, filtered search and content negotiation.
 */
public class GetBookingTests extends BaseTest {

    @Test(groups = "regression")
    public void bookingListContainsCreatedBooking() {
        int id = createBooking(BookingTestData.aValidBooking()).getBookingid();

        List<Integer> allIds = bookingClient.getAll()
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getList("bookingid");

        assertThat(allIds, hasItem(id));
    }

    @Test(groups = "regression")
    public void filterByFirstnameFindsExactlyTheCreatedBooking() {
        Booking booking = BookingTestData.aUniquelyNamedBooking();
        int id = createBooking(booking).getBookingid();

        Response response = bookingClient.getFiltered(Map.of("firstname", booking.getFirstname()));

        response.then().statusCode(200);
        List<Integer> matches = response.jsonPath().getList("bookingid");
        assertThat("unique first name must match exactly one booking", matches, equalTo(List.of(id)));
    }

    @Test(groups = "regression")
    public void jsonIsTheDefaultRepresentation() {
        int id = createBooking(BookingTestData.aValidBooking()).getBookingid();

        bookingClient.getById(id)
                .then()
                .statusCode(200)
                .contentType(containsString("application/json"));
    }

    @Test(groups = "regression")
    public void xmlIsReturnedWhenRequested() {
        Booking booking = BookingTestData.aValidBooking();
        int id = createBooking(booking).getBookingid();

        given(SpecFactory.jsonRequest())
                // Plain string, not ContentType.XML: see SpecFactory for why compound accept values are rejected.
                .accept("application/xml")
                .pathParam("id", id)
                .when()
                .get("/booking/{id}")
                .then()
                .statusCode(200)
                // The API does serve XML here, but mislabels it as text/html, so assert the body, not the header.
                .body("booking.firstname", equalTo(booking.getFirstname()))
                .body("booking.lastname", equalTo(booking.getLastname()))
                .body("booking.bookingdates.checkin", equalTo(booking.getBookingdates().getCheckin()));
    }
}
