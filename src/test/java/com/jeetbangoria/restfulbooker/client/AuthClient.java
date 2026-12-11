package com.jeetbangoria.restfulbooker.client;

import com.jeetbangoria.restfulbooker.config.ConfigManager;
import com.jeetbangoria.restfulbooker.model.AuthRequest;
import com.jeetbangoria.restfulbooker.specs.SpecFactory;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Thin wrapper over the {@code /auth} endpoint.
 */
public class AuthClient {

    public Response createToken(String username, String password) {
        return given(SpecFactory.jsonRequest())
                .body(new AuthRequest(username, password))
                .when()
                .post("/auth");
    }

    /**
     * Raw credential map — unlike {@link #createToken(String, String)} this allows
     * absent fields, which negative tests need.
     */
    public Response createToken(Map<String, String> credentials) {
        return given(SpecFactory.jsonRequest())
                .body(credentials)
                .when()
                .post("/auth");
    }

    /**
     * Token for the default demo user. Fails fast when the API does not issue one,
     * so a broken auth endpoint surfaces immediately instead of as confusing 403s downstream.
     */
    public String tokenForDefaultUser() {
        Response response = createToken(ConfigManager.username(), ConfigManager.password());
        response.then().statusCode(200);
        String token = response.jsonPath().getString("token");
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("Auth endpoint returned no token: " + response.asString());
        }
        return token;
    }
}
