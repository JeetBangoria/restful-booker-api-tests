package com.jeetbangoria.restfulbooker.tests;

import com.jeetbangoria.restfulbooker.specs.SpecFactory;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

/**
 * Smoke test: the API health check endpoint must be up before anything else is worth running.
 */
public class HealthCheckTest {

    @Test(groups = "smoke")
    public void pingReturnsCreated() {
        given(SpecFactory.jsonRequest())
                .when()
                .get("/ping")
                .then()
                .statusCode(201);
    }
}
