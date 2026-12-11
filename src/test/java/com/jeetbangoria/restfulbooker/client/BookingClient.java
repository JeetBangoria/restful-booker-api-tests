package com.jeetbangoria.restfulbooker.client;

import com.jeetbangoria.restfulbooker.model.Booking;
import com.jeetbangoria.restfulbooker.specs.SpecFactory;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Thin wrapper over the {@code /booking} endpoints. Methods return the raw
 * {@link Response} so tests stay free to assert on status, body and headers.
 */
public class BookingClient {

    public Response ping() {
        return given(SpecFactory.jsonRequest())
                .when()
                .get("/ping");
    }

    public Response create(Booking booking) {
        return given(SpecFactory.jsonRequest())
                .body(booking)
                .when()
                .post("/booking");
    }

    public Response getById(int id) {
        return given(SpecFactory.jsonRequest())
                .pathParam("id", id)
                .when()
                .get("/booking/{id}");
    }

    public Response getAll() {
        return given(SpecFactory.jsonRequest())
                .when()
                .get("/booking");
    }

    public Response getFiltered(Map<String, String> filters) {
        return given(SpecFactory.jsonRequest())
                .queryParams(filters)
                .when()
                .get("/booking");
    }

    public Response update(int id, Booking booking, String token) {
        return given(SpecFactory.jsonRequest())
                .cookie("token", token)
                .pathParam("id", id)
                .body(booking)
                .when()
                .put("/booking/{id}");
    }

    /**
     * RESTful Booker also accepts HTTP Basic auth in place of the token cookie.
     */
    public Response updateWithBasicAuth(int id, Booking booking, String username, String password) {
        return given(SpecFactory.jsonRequest())
                .auth().preemptive().basic(username, password)
                .pathParam("id", id)
                .body(booking)
                .when()
                .put("/booking/{id}");
    }

    public Response updateUnauthenticated(int id, Booking booking) {
        return given(SpecFactory.jsonRequest())
                .pathParam("id", id)
                .body(booking)
                .when()
                .put("/booking/{id}");
    }

    public Response partialUpdate(int id, Map<String, Object> fields, String token) {
        return given(SpecFactory.jsonRequest())
                .cookie("token", token)
                .pathParam("id", id)
                .body(fields)
                .when()
                .patch("/booking/{id}");
    }

    public Response delete(int id, String token) {
        return given(SpecFactory.jsonRequest())
                .cookie("token", token)
                .pathParam("id", id)
                .when()
                .delete("/booking/{id}");
    }

    public Response deleteUnauthenticated(int id) {
        return given(SpecFactory.jsonRequest())
                .pathParam("id", id)
                .when()
                .delete("/booking/{id}");
    }
}
