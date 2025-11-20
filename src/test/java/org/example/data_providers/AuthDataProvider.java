package org.example.data_providers;

import org.testng.annotations.DataProvider;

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

    @DataProvider(name = "signupDataWithValidCredentials")
    public Object[][] signupDataWithValidCredentials() {
        // String username,
        //            String password,
        //            String name,
        //            String email,
        //            String phone
        return new Object[][]{
                // username - password - name - email - phone
                {"phoenix", "phoenix", "phoenix@gmail.com", "+20111111111"},
                {"dragon", "dragon", "dragon@gmail.com", "+20111111111"}
        };
    }
}
