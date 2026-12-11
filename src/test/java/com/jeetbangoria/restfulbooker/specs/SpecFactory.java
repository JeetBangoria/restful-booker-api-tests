package com.jeetbangoria.restfulbooker.specs;

import com.jeetbangoria.restfulbooker.config.ConfigManager;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Factory for the shared REST Assured request specifications.
 */
public final class SpecFactory {

    private SpecFactory() {
    }

    /**
     * Base specification for the JSON API: configured base URI, JSON content type
     * and an {@code Accept: application/json} header.
     *
     * <p>The accept header is set as a plain string on purpose: RestAssured's
     * {@link ContentType#JSON} expands to a compound accept value
     * ({@code application/json, application/javascript, text/javascript, text/json})
     * which RESTful Booker's abuse protection rejects with a 418 on booking mutations.
     */
    public static RequestSpecification jsonRequest() {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigManager.baseUri())
                .setContentType(ContentType.JSON)
                .setAccept("application/json")
                .build();
    }
}
