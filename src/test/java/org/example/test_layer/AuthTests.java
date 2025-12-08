package org.example.test_layer;

import io.qameta.allure.Description;
import io.qameta.allure.Story;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.POJOs.error.ErrorResponse;
import org.example.POJOs.login.LoginUserRequest;
import org.example.POJOs.login.LoginUserResponse;
import org.example.POJOs.signup.SignupUserRequest;
import org.example.base.BaseTest;
import org.example.clients.AuthUser;
import org.example.data_providers.AuthDataProvider;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.InputStream;
import java.util.Map;


import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchema;
import static org.example.base.ThreadSafeStore.authUser;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

public class AuthTests extends BaseTest {

    // happy path
    public Response successfullyLogin(String username, String password){
        // step 1 : sign up
        // try to log in with username and password if it pass don't sign up
        LoginUserRequest loginUserRequest = new LoginUserRequest()
                .setUsername(username)
                .setPassword(password);
        Response loginUserResponse = authUser().loginUser(loginUserRequest);
        if(loginUserResponse.getStatusCode() == HttpStatus.SC_OK){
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
        return response;
    }

    @Story("Login User")
    @Description("Should be able to login successfully and receive session cookies")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToLoginSuccessfully(String username, String password) {
        Response response = successfullyLogin(username, password);
        LoginUserResponse loginUserResponse = response.as(LoginUserResponse.class);
        assertThat(loginUserResponse.getCustomer().getUsername(), equalTo(username));
        Map<String, String> cookies = response.getCookies();
        assertThat(
                cookies.containsKey("connect.sid"),
                equalTo(true)
        );
        assertThat("Expected 'connect.sid' cookie was not found.", cookies.containsKey("connect.sid"));
    }

    private SignupUserRequest GetCustomerData(String username, String password){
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
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToSignupSuccessfully(String username, String password) {
        // delete this user first if it exists
        LoginUserRequest loginUserRequest = new LoginUserRequest()
                .setUsername(username)
                .setPassword(password);
        Response loginUserResponse = authUser().loginUser(loginUserRequest);
        if(loginUserResponse.getStatusCode() == HttpStatus.SC_OK){
            int customerId = loginUserResponse.jsonPath().getInt("customer.id");
            Cookies sessionCookies = loginUserResponse.getDetailedCookies();
            customerClient.deleteCustomer(customerId, sessionCookies);
        }
        SignupUserRequest signupUserRequest = GetCustomerData(username, password);
        Response response = new AuthUser().signupUser(signupUserRequest);

        InputStream schema = getClass().getClassLoader().getResourceAsStream("schemas/signup-schema.json");
        Assert.assertNotNull(schema);
        response.then()
                .log()
                .all()
                .statusCode(HttpStatus.SC_CREATED)
                .body(matchesJsonSchema(schema));
        LoginUserResponse loginUserResponse2 = response.as(LoginUserResponse.class);
        assertThat(loginUserResponse2.getCustomer().getUsername(), equalTo(signupUserRequest.getUsername()));
        Map<String, String> cookies = response.getCookies();
        assertThat(
                cookies.containsKey("connect.sid"),
                equalTo(true)
        );
    }

    @Story("Login User")
    @Description("Signup then login successfully")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void signupThenLoginSuccessfully(String username, String password){
        // delete this user first if it exists
        LoginUserRequest loginUserRequest = new LoginUserRequest()
                .setUsername(username)
                .setPassword(password);
        Response loginUserResponse = authUser().loginUser(loginUserRequest);
        if(loginUserResponse.getStatusCode() == HttpStatus.SC_OK){
            int customerId = loginUserResponse.jsonPath().getInt("customer.id");
            Cookies sessionCookies = loginUserResponse.getDetailedCookies();
            customerClient.deleteCustomer(customerId, sessionCookies);
        }
        SignupUserRequest signupUserRequest = GetCustomerData(username, password);
        Response response = new AuthUser().signupUser(signupUserRequest);
        response.then().statusCode(HttpStatus.SC_CREATED);
        LoginUserResponse loginUserResponse2 = response.as(LoginUserResponse.class);
        assertThat(loginUserResponse2.getCustomer().getUsername(), equalTo(signupUserRequest.getUsername()));
        Map<String, String> cookies = response.getCookies();
        assertThat(
                cookies.containsKey("connect.sid"),
                equalTo(true)
        );
        assertThat("Expected 'connect.sid' cookie was not found.", cookies.containsKey("connect.sid"));
    }

    @Story("Logout User")
    @Description("Should be able to logout successfully")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToLogoutSuccessfully(String username, String password) {
        // step 1 : customer logged in
        LoginUserRequest loginUserRequest = new LoginUserRequest()
                .setUsername(username)
                .setPassword(password);
        Response loginUserResponse = new AuthUser().loginUser(loginUserRequest);
        loginUserResponse.then().statusCode(HttpStatus.SC_OK);
        Map<String, String> cookies = loginUserResponse.getCookies();
        assertThat(
                cookies.containsKey("connect.sid"),
                equalTo(true)
        );
        Cookies sessionCookies = loginUserResponse.getDetailedCookies();
        // step 2 : customer logged out
        Response logoutResponse = new AuthUser().logoutUser(sessionCookies);
        logoutResponse.then().statusCode(HttpStatus.SC_OK);
    }

    // sad path
    @Story("Login User")
    @Description("Should not be able to login with invalid credentials")
    @Test(dataProvider = "loginDataWithInvalidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToLoginWithInvalidCredentials(String username, String password, String expectedErrorMessage) {
        LoginUserRequest loginUserRequest = new LoginUserRequest()
                .setUsername(username)
                .setPassword(password);
        Response response = authUser().loginUser(loginUserRequest);
        response.then().statusCode(HttpStatus.SC_UNAUTHORIZED);
        ErrorResponse error = response.as(ErrorResponse.class);
        assertThat(error.getError().getInfo(), equalTo(expectedErrorMessage));
    }

    @Story("Logout User")
    @Description("Should not be able to logout without logging in first")
    @Test
    public void shouldNotBeAbleToLogoutWithoutLoggingInFirst() {
        Cookies sessionCookies = new Cookies();
        Response logoutResponse = new AuthUser().logoutUser(sessionCookies);
        logoutResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);
        ErrorResponse error = logoutResponse.as(ErrorResponse.class);
        assertThat(error.getError().getInfo(), equalTo("Unauthorized"));
    }

}
