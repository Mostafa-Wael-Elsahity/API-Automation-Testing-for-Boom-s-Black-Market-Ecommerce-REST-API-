package org.example.data_providers;

import io.restassured.http.Cookies;
import org.testng.annotations.DataProvider;

import java.util.List;

public class AuthDataProvider {
    @DataProvider(name = "loginDataWithValidCredentials")
    public Object[][] loginDataWithValidCredentials() {
        return new Object[][]{
                {"alexnes", "password"}
        };
    }

    @DataProvider(name = "loginDataWithInvalidCredentials")
    public Object[][] loginDataWithInvalidCredentials() {
        return new Object[][]{
                {"invalid_username", "password", "Invalid username or password"},
                {"alexnes", "invalid_password", "Invalid username or password"},
                {"invalid_username", "invalid_password", "Invalid username or password"},
                {"","invalid_password", "username is required"},
                {"invalid_username","", "password is required"}
        };
    }

}
