package org.example.test_layer;

import com.github.javafaker.Faker;
import io.qameta.allure.Description;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.POJOs.error.ErrorResponse;
import org.example.POJOs.login.LoginUserRequest;
import org.example.POJOs.login.LoginUserResponse;
import org.example.POJOs.signup.SignupUserRequest;
import org.example.base.BaseTest;
import org.example.clients.AuthUser;
import org.example.core.Routes;
import org.example.data_providers.AuthDataProvider;
import org.example.util.PropertiesReader;
import org.testng.annotations.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.example.core.SpecBuilder.getRequestSpec;
import static org.example.core.SpecBuilder.getResponseSpec;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

public class AuthTests extends BaseTest {

    @Story("Login User")
    @Description("Should be able to login successfully and receive session cookies")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToLoginSuccessfully(String username, String password) {
        LoginUserRequest loginUserRequest = new LoginUserRequest()
                .setUsername(username)
                .setPassword(password);
        Response response = new AuthUser().loginUser(loginUserRequest);
        response.then().statusCode(HttpStatus.SC_OK);

        LoginUserResponse loginUserResponse = response.as(LoginUserResponse.class);
        assertThat(loginUserResponse.getCustomer().getUsername(), equalTo(loginUserRequest.getUsername()));
        Map<String, String> cookies = response.getCookies();
        assertThat(
                cookies.containsKey("connect.sid"),
                equalTo(true)
        );
        BaseTest.cookies = response.getCookies();
        System.out.println("Cookies received upon login: " + cookies);
        PropertiesReader.setProperty("connect.sid", cookies.get("connect.sid"));
        assertThat("Expected 'connect.sid' cookie was not found.", cookies.containsKey("connect.sid"));
    }

    @Story("Login User")
    @Description("Should not be able to login with invalid credentials")
    @Test(dataProvider = "loginDataWithInvalidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToLoginWithInvalidCredentials(String username, String password, String expectedErrorMessage) {
        LoginUserRequest loginUserRequest = new LoginUserRequest()
                .setUsername(username)
                .setPassword(password);

        ErrorResponse errorResponse = given(getRequestSpec())
                .body(loginUserRequest)
        .when()
                .post(Routes.LOGIN_USER)
        .then()
                .spec(getResponseSpec())
                .assertThat()
                .statusCode(HttpStatus.SC_UNAUTHORIZED)
                .extract()
                .as(ErrorResponse.class);

        assertThat(errorResponse.getError().getInfo(), equalTo(expectedErrorMessage));
    }

    @Story("Signup Customer")
    @Description("Should be able to signup successfully")
    @Test
    public void shouldBeAbleToSignupSuccessfully() {
        Faker faker = new Faker();
        String username = faker.name().username().replaceAll("[^a-zA-Z0-9_-]", "");
        SignupUserRequest signupUserRequest = new SignupUserRequest()
                .setUsername(faker.name().username())
                .setPassword(faker.internet().password())
                .setName(faker.name().fullName())
                .setEmail(faker.internet().emailAddress())
                .setPhone(faker.phoneNumber().phoneNumber());
        Response response = new AuthUser().signupUser(signupUserRequest);
        response.then().log().all().statusCode(HttpStatus.SC_OK);
    }

    @Story("Logout User")
    @Description("Should be able to logout successfully")
    @Test
    public void shouldBeAbleToLogoutSuccessfully() {
        given(getRequestSpec())
                .when()
                .post(Routes.LOGOUT_USER)
                .then()
                .spec(getResponseSpec())
                .assertThat()
                .statusCode(HttpStatus.SC_OK);
    }

}
