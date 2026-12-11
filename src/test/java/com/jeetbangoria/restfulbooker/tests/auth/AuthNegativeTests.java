package com.jeetbangoria.restfulbooker.tests.auth;

import com.jeetbangoria.restfulbooker.tests.BaseTest;
import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.nullValue;

/**
 * Negative path for {@code POST /auth}. The API answers bad logins with 200 and a
 * {@code reason} of {@code "Bad credentials"} instead of a 4xx — these tests pin that contract.
 */
public class AuthNegativeTests extends BaseTest {

    @DataProvider(name = "badCredentials")
    public Object[][] badCredentials() {
        Map<String, String> wrongPassword = new HashMap<>();
        wrongPassword.put("username", "admin");
        wrongPassword.put("password", "definitely-wrong");

        Map<String, String> unknownUser = new HashMap<>();
        unknownUser.put("username", "not-a-real-user");
        unknownUser.put("password", "password123");

        Map<String, String> missingFields = new HashMap<>();

        return new Object[][] {
                {wrongPassword},
                {unknownUser},
                {missingFields},
        };
    }

    @Test(dataProvider = "badCredentials", groups = "regression")
    public void badCredentialsReturnReasonAndNoToken(Map<String, String> credentials) {
        Response response = authClient.createToken(credentials);

        response.then().statusCode(200);
        assertThat(response.jsonPath().getString("reason"), equalTo("Bad credentials"));
        assertThat("no token may be issued for a bad login",
                response.jsonPath().getString("token"), nullValue());
    }
}
