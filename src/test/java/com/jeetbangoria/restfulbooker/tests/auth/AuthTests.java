package com.jeetbangoria.restfulbooker.tests.auth;

import com.jeetbangoria.restfulbooker.config.ConfigManager;
import com.jeetbangoria.restfulbooker.tests.BaseTest;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Positive path for {@code POST /auth}.
 */
public class AuthTests extends BaseTest {

    @Test(groups = "regression")
    public void validCredentialsReturnToken() {
        Response response = authClient.createToken(ConfigManager.username(), ConfigManager.password());

        response.then().statusCode(200);
        String token = response.jsonPath().getString("token");
        assertThat("auth must return a token", token, notNullValue());
        assertThat("token must not be empty", token.isBlank(), is(false));
    }
}
