package org.example.test_layer;

import io.qameta.allure.Description;
import io.qameta.allure.Story;
import io.restassured.http.Cookies;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.POJOs.cart.CartItem;
import org.example.POJOs.login.LoginUserRequest;
import org.example.base.BaseTest;
import org.example.clients.AuthUser;
import org.example.clients.CartClient;
import org.example.data_providers.AuthDataProvider;
import org.example.data_providers.CustomerDataProvider;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

public class CartTest extends BaseTest {

    // happy path
    @Story("Get Customer Cart Items")
    @Description("Authorized to get customer cart items successfully by customer id")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void getCustomerCartItemsSuccessfullyByCustomerId(String username, String password){
        // step1 : login successfully
        LoginUserRequest loginUserRequest = new LoginUserRequest()
                .setUsername(username)
                .setPassword(password);
        Response loginUserResponse = new AuthUser().loginUser(loginUserRequest);
        loginUserResponse.then()
                        .log()
                        .all()
                        .statusCode(HttpStatus.SC_OK);
        int customerId = loginUserResponse.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loginUserResponse.getDetailedCookies();

        // step2 : get customer cart items
        CartClient cartClient = new CartClient();
        Response response = cartClient.getCustomerCartItems(customerId, sessionCookies);
        InputStream schema = getClass().getClassLoader().getResourceAsStream("schemas/cart-schema.json");
        Assert.assertNotNull(schema);
        response.then()
                .log()
                .all()
                .statusCode(HttpStatus.SC_OK)
                .body(JsonSchemaValidator.matchesJsonSchema(schema));
    }

    @Story("Update Customer Cart Items")
    @Description("Authorized to Update Customer Cart Items successfully")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void updateCustomerCartItemsSuccessfullyByCustomerId(String username, String password){
        // step1 : login successfully
        LoginUserRequest loginUserRequest = new LoginUserRequest()
                .setUsername(username)
                .setPassword(password);
        Response loginUserResponse = new AuthUser().loginUser(loginUserRequest);
        loginUserResponse.then()
                .log()
                .all()
                .statusCode(HttpStatus.SC_OK);
        int customerId = loginUserResponse.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loginUserResponse.getDetailedCookies();
        List<CartItem> cartItemList = new ArrayList<>();
        CartClient cartClient = new CartClient();
        // step2 : update customer cart items
        Response response = cartClient.replaceCartContents(customerId, cartItemList, sessionCookies);
        InputStream schema = getClass().getClassLoader().getResourceAsStream("schemas/cart-schema.json");
        Assert.assertNotNull(schema);
        response.then()
                .log()
                .all()
                .statusCode(HttpStatus.SC_OK)
                .body(JsonSchemaValidator.matchesJsonSchema(schema));
    }

    // sad path
    @Story("Get Customer Cart Items")
    @Description("Unable to get Customer Cart Items by non-existent customer id")
    @Test(dataProvider = "nonExistCustomerIds", dataProviderClass = CustomerDataProvider.class)
    public void getNonExistentCustomerCartItems(int customerId){
        CartClient cartClient = new CartClient();
        Cookies sessionCookies = new Cookies();
        Response response = cartClient.getCustomerCartItems(customerId, sessionCookies);
        response.then()
                .log()
                .all()
                .statusCode(HttpStatus.SC_NOT_FOUND)
                .body("error.info", equalTo("Not found."));
    }

    @Story("Update Customer Cart Items")
    @Description("Unable to update Customer Cart Items by non-existent customer id")
    @Test(dataProvider = "nonExistCustomerIds", dataProviderClass = CustomerDataProvider.class)
    public void updateNonExistentCustomerCartItems(int customerId){
        CartClient cartClient = new CartClient();
        List<CartItem> cartItemList = new ArrayList<>();
        Cookies sessionCookies = new Cookies();
        Response response = cartClient.replaceCartContents(customerId, cartItemList, sessionCookies);
        response.then()
                .log()
                .all()
                .statusCode(HttpStatus.SC_NOT_FOUND)
                .body("error.info", equalTo("Not found."));
    }

    @Story("Update Customer Cart Items")
    @Description("Unauthorized to update Customer Cart Items by existent customer id")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void updateunautherizedcustomercartitems(String username, String password){
        // step1 : get customer id from login
        LoginUserRequest loginUserRequest = new LoginUserRequest()
                .setUsername(username)
                .setPassword(password);
        Response loginUserResponse = new AuthUser().loginUser(loginUserRequest);
        loginUserResponse.then()
                .log()
                .all()
                .statusCode(HttpStatus.SC_OK);
        int customerId = loginUserResponse.jsonPath().getInt("customer.id");
        CartClient cartClient = new CartClient();
        List<CartItem> cartItemList = new ArrayList<>();
        Cookies sessionCookies = new Cookies();
        Response response = cartClient.replaceCartContents(customerId, cartItemList, sessionCookies);
        response.then()
                .log()
                .all()
                .statusCode(HttpStatus.SC_NOT_FOUND)
                .body("error.info", equalTo("Not found."));
        assertThat("Able to update customer cart Items by unauthorized customer with existent customer id", response.getStatusCode(), equalTo(HttpStatus.SC_NOT_FOUND));
    }

    @Story("Update Customer Cart Items")
    @Description("Unauthorized to update Customer Cart Items by non-existent customer id")
    @Test(dataProvider = "nonExistCustomerIds", dataProviderClass = CustomerDataProvider.class)
    public void updateunautherizedcustomercartitems(int customerId) {
        CartClient cartClient = new CartClient();
        List<CartItem> cartItemList = new ArrayList<>();
        Cookies sessionCookies = new Cookies();
        Response response = cartClient.replaceCartContents(customerId, cartItemList, sessionCookies);
        response.then()
                .log()
                .all()
                .statusCode(HttpStatus.SC_NOT_FOUND)
                .body("error.info", equalTo("Not found."));
    }


}
