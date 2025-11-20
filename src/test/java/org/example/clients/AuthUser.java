package org.example.clients;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.example.POJOs.login.LoginUserRequest;
import org.example.core.Routes;
import org.example.core.SpecBuilder;
import org.example.POJOs.signup.SignupUserRequest;


import static io.restassured.RestAssured.given;

public class AuthUser {

    @Step("Login user with username: {loginUserRequest.username}")
    public Response loginUser(LoginUserRequest loginUserRequest) {
        return given(SpecBuilder.getRequestSpec())
                .body(loginUserRequest)
                .when()
                .post(Routes.LOGIN_USER)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

    @Step("Signup user with username: {signupUserRequest.username}")
    public Response signupUser(SignupUserRequest signupUserRequest) {
        return given(SpecBuilder.getRequestSpec())
                .body(signupUserRequest)
                .when()
                .post(Routes.SIGNUP_USER)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

    @Step("Logout user")
    public Response logoutUser(String cookie) {
        return given(SpecBuilder.getRequestSpec())
                .cookie(cookie)
                .when()
                .post(Routes.LOGOUT_USER)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }
}


