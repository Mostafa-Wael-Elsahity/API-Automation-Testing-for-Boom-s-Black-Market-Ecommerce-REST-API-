package org.example.test_layer;

import io.qameta.allure.*;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.POJOs.error.ErrorResponse;
import org.example.POJOs.login.LoginUserRequest;
import org.example.POJOs.login.LoginUserResponse;
import org.example.POJOs.signup.SignupUserRequest;
import org.example.base.BaseTest;
import org.example.clients.AuthUser;
import org.example.context.auth.AuthContext;
import org.example.data_providers.AuthDataProvider;
import org.testng.annotations.Test;

import java.io.InputStream;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchema;
import static org.assertj.core.api.Assertions.assertThat;
import static org.example.base.ThreadSafeStore.authUser;

@Epic("E-commerce")
@Feature("Authentication")
public class AuthTests extends BaseTest {

    // happy path
    public Response successfullyLogin(String username, String password) {
        // step 1 : sign up
        // try to log in with username and password if it pass don't sign up
        LoginUserRequest loginUserRequest = new LoginUserRequest()
                .setUsername(username)
                .setPassword(password);
        Response loginUserResponse = authUser().loginUser(loginUserRequest);
        if (loginUserResponse.getStatusCode() == HttpStatus.SC_OK) {
            AuthContext.setCustomerId(loginUserResponse.jsonPath().getInt("customer.id"));
            AuthContext.setSessionCookies(loginUserResponse.getDetailedCookies());
            return loginUserResponse;
        }

        SignupUserRequest signupUserRequest = GetCustomerData(username, password);
        Response signupResponse = new AuthUser().signupUser(signupUserRequest);
        signupResponse.then().statusCode(HttpStatus.SC_CREATED);

        // step 2 : login
        loginUserRequest = new LoginUserRequest()
                .setUsername(username)
                .setPassword(password);
        Response response = authUser().loginUser(loginUserRequest);
        response.then().statusCode(HttpStatus.SC_OK);
        AuthContext.setCustomerId(response.jsonPath().getInt("customer.id"));
        AuthContext.setSessionCookies(response.getDetailedCookies());
        return response;
    }

    @Story("Login User")
    @Description("Should be able to login successfully and receive session cookies")
    @Severity(SeverityLevel.CRITICAL)
    @Test(priority = 1, groups = {"smoke", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToLoginSuccessfully(String username, String password) {
        Response response = successfullyLogin(username, password);
        response.then().statusCode(HttpStatus.SC_OK);

        LoginUserResponse loginUserResponse = response.as(LoginUserResponse.class);

        assertThat(loginUserResponse.getCustomer().getUsername())
                .as("Username should match the logged-in user")
                .isEqualTo(username);

        assertThat(response.getCookies())
                .as("Session cookie 'connect.sid' should be present")
                .containsKey("connect.sid");
    }

    private SignupUserRequest GetCustomerData(String username, String password) {
        String name = faker.name().fullName();
        String email = faker.internet().emailAddress();
        String phone = faker.phoneNumber().phoneNumber();

        return new SignupUserRequest()
                .setUsername(username)
                .setPassword(password)
                .setName(name)
                .setEmail(email)
                .setPhone(phone);
    }

    @Story("Signup Customer")
    @Description("Should be able to signup successfully")
    @Severity(SeverityLevel.CRITICAL)
    @Test(priority = 2, groups = {"smoke", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToSignupSuccessfully(String username, String password) {
        // delete this user first if it exists
        LoginUserRequest loginUserRequest = new LoginUserRequest()
                .setUsername(username)
                .setPassword(password);
        Response loginUserResponse = authUser().loginUser(loginUserRequest);
        if (loginUserResponse.getStatusCode() == HttpStatus.SC_OK) {
            int customerId = loginUserResponse.jsonPath().getInt("customer.id");
            Cookies sessionCookies = loginUserResponse.getDetailedCookies();
            customerClient.deleteCustomer(customerId, sessionCookies).then();
        }
        SignupUserRequest signupUserRequest = GetCustomerData(username, password);
        Response response = new AuthUser().signupUser(signupUserRequest);

        InputStream schema = getClass().getClassLoader().getResourceAsStream("schemas/signup-schema.json");
        assertThat(schema).as("JSON schema should not be null").isNotNull();

        response.then()
                .statusCode(HttpStatus.SC_CREATED)
                .body(matchesJsonSchema(schema));

        LoginUserResponse loginUserResponse2 = response.as(LoginUserResponse.class);

        assertThat(loginUserResponse2.getCustomer().getUsername())
                .as("Username should match the signed-up user")
                .isEqualTo(signupUserRequest.getUsername());

        assertThat(response.getCookies())
                .as("Session cookie 'connect.sid' should be present after signup")
                .containsKey("connect.sid");
    }

    @Story("Login User")
    @Description("Signup then login successfully")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 3, groups = {"sanity", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void signupThenLoginSuccessfully(String username, String password) {
        // delete this user first if it exists
        LoginUserRequest loginUserRequest = new LoginUserRequest()
                .setUsername(username)
                .setPassword(password);
        Response loginUserResponse = authUser().loginUser(loginUserRequest);
        if (loginUserResponse.getStatusCode() == HttpStatus.SC_OK) {
            int customerId = loginUserResponse.jsonPath().getInt("customer.id");
            Cookies sessionCookies = loginUserResponse.getDetailedCookies();
            customerClient.deleteCustomer(customerId, sessionCookies).then();
        }
        SignupUserRequest signupUserRequest = GetCustomerData(username, password);
        Response response = new AuthUser().signupUser(signupUserRequest);
        response.then().statusCode(HttpStatus.SC_CREATED);

        LoginUserResponse loginUserResponse2 = response.as(LoginUserResponse.class);

        assertThat(loginUserResponse2.getCustomer().getUsername())
                .as("Username should match the signed-up user")
                .isEqualTo(signupUserRequest.getUsername());

        assertThat(response.getCookies())
                .as("Session cookie 'connect.sid' should be present after signup")
                .containsKey("connect.sid");
    }

    @Story("Logout User")
    @Description("Should be able to logout successfully")
    @Severity(SeverityLevel.CRITICAL)
    @Test(priority = 4, groups = {"smoke", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToLogoutSuccessfully(String username, String password) {
        // step 1 : customer logged in
        Response loginUserResponse = successfullyLogin(username, password);
        loginUserResponse.then().statusCode(HttpStatus.SC_OK);

        assertThat(loginUserResponse.getCookies())
                .as("Session cookie 'connect.sid' should be present after login")
                .containsKey("connect.sid");

        Cookies sessionCookies = loginUserResponse.getDetailedCookies();
        // step 2 : customer logged out
        Response logoutResponse = new AuthUser().logoutUser(sessionCookies);
        logoutResponse.then().statusCode(HttpStatus.SC_OK);
    }

    // sad path
    @Story("Login User")
    @Description("Should not be able to login with invalid credentials")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 5, groups = {"regression"}, dataProvider = "loginDataWithInvalidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToLoginWithInvalidCredentials(String username, String password, String expectedErrorMessage) {
        LoginUserRequest loginUserRequest = new LoginUserRequest()
                .setUsername(username)
                .setPassword(password);
        Response response = authUser().loginUser(loginUserRequest);
        response.then().statusCode(HttpStatus.SC_UNAUTHORIZED);

        ErrorResponse error = response.as(ErrorResponse.class);

        assertThat(error.getError().getInfo())
                .as("Error message for invalid login should be correct")
                .isEqualTo(expectedErrorMessage);
    }

    @Story("Logout User")
    @Description("Should not be able to logout without logging in first")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 6, groups = {"regression"})
    public void shouldNotBeAbleToLogoutWithoutLoggingInFirst() {
        Cookies sessionCookies = new Cookies();
        Response logoutResponse = new AuthUser().logoutUser(sessionCookies);
        logoutResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);

        ErrorResponse error = logoutResponse.as(ErrorResponse.class);

        assertThat(error.getError().getInfo())
                .as("Error message for unauthorized logout should be correct")
                .isEqualTo("Unauthorized");
    }

}
