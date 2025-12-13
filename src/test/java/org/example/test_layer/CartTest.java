package org.example.test_layer;

import io.qameta.allure.*;
import io.restassured.http.Cookies;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.POJOs.cart.CartItem;
import org.example.base.BaseTest;
import org.example.clients.CartClient;
import org.example.context.auth.AuthContext;
import org.example.data_providers.AuthDataProvider;
import org.example.data_providers.CustomerDataProvider;
import org.testng.annotations.Test;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("E-commerce")
@Feature("Cart")
public class CartTest extends BaseTest {

    // happy path
    @Story("Get Customer Cart Items")
    @Description("Authorized to get customer cart items successfully by customer id")
    @Severity(SeverityLevel.CRITICAL)
    @Test(priority = 1, groups = {"smoke", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void getCustomerCartItemsSuccessfullyByCustomerId(String username, String password) {
        // step1 : login successfully
        new AuthTests().successfullyLogin(username, password);

        // step2 : get customer cart items
        CartClient cartClient = new CartClient();
        Response response = cartClient.getCustomerCartItems(AuthContext.getCustomerId(), AuthContext.getSessionCookies());
        InputStream schema = getClass().getClassLoader().getResourceAsStream("schemas/cart-schema.json");
        assertThat(schema).as("Cart JSON schema should not be null").isNotNull();
        response.then()
                .statusCode(HttpStatus.SC_OK)
                .body(JsonSchemaValidator.matchesJsonSchema(schema));
    }

    @Story("Update Customer Cart Items")
    @Description("Authorized to Update Customer Cart Items successfully")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 2, groups = {"sanity", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void updateCustomerCartItemsSuccessfullyByCustomerId(String username, String password) {
        // step1 : login successfully
        new AuthTests().successfullyLogin(username, password);

        List<CartItem> cartItemList = new ArrayList<>();
        CartClient cartClient = new CartClient();
        // step2 : update customer cart items
        Response response = cartClient.replaceCartContents(AuthContext.getCustomerId(), cartItemList, AuthContext.getSessionCookies());
        InputStream schema = getClass().getClassLoader().getResourceAsStream("schemas/cart-schema.json");
        assertThat(schema).as("Cart JSON schema should not be null").isNotNull();
        response.then()
                .statusCode(HttpStatus.SC_OK)
                .body(JsonSchemaValidator.matchesJsonSchema(schema));
    }

    // sad path
    @Story("Get Customer Cart Items")
    @Description("Unable to get Customer Cart Items by non-existent customer id")
    @Severity(SeverityLevel.MINOR)
    @Test(priority = 3, groups = {"regression"}, dataProvider = "nonExistCustomerIds", dataProviderClass = CustomerDataProvider.class)
    public void getNonExistentCustomerCartItems(int customerId) {
        CartClient cartClient = new CartClient();
        Cookies sessionCookies = new Cookies();
        Response response = cartClient.getCustomerCartItems(customerId, sessionCookies);
        response.then()
                .statusCode(HttpStatus.SC_NOT_FOUND);
        assertThat(response.jsonPath().getString("error.info"))
                .as("Error message for non-existent customer should be correct")
                .isEqualTo("Not found.");
    }

    @Story("Update Customer Cart Items")
    @Description("Unable to update Customer Cart Items by non-existent customer id")
    @Severity(SeverityLevel.MINOR)
    @Test(priority = 4, groups = {"regression"}, dataProvider = "nonExistCustomerIds", dataProviderClass = CustomerDataProvider.class)
    public void updateNonExistentCustomerCartItems(int customerId) {
        CartClient cartClient = new CartClient();
        List<CartItem> cartItemList = new ArrayList<>();
        Cookies sessionCookies = new Cookies();
        Response response = cartClient.replaceCartContents(customerId, cartItemList, sessionCookies);
        response.then()
                .statusCode(HttpStatus.SC_NOT_FOUND);
        assertThat(response.jsonPath().getString("error.info"))
                .as("Error message for non-existent customer should be correct")
                .isEqualTo("Not found.");
    }

    @Story("Update Customer Cart Items")
    @Description("Unauthorized to update Customer Cart Items by existent customer id")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 5, groups = {"regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void updateUnauthorizedCustomerCartItemsWithExistentId(String username, String password) {
        // step1 : get customer id from login
        new AuthTests().successfullyLogin(username, password);

        CartClient cartClient = new CartClient();
        List<CartItem> cartItemList = new ArrayList<>();
        Cookies sessionCookies = new Cookies();
        Response response = cartClient.replaceCartContents(AuthContext.getCustomerId(), cartItemList, sessionCookies);
        response.then()
                .statusCode(HttpStatus.SC_NOT_FOUND);
        assertThat(response.jsonPath().getString("error.info"))
                .as("Error message for unauthorized update should be correct")
                .isEqualTo("Not found.");
    }

    @Story("Update Customer Cart Items")
    @Description("Unauthorized to update Customer Cart Items by non-existent customer id")
    @Severity(SeverityLevel.MINOR)
    @Test(priority = 6, groups = {"regression"}, dataProvider = "nonExistCustomerIds", dataProviderClass = CustomerDataProvider.class)
    public void updateUnauthorizedCustomerCartItemsWithNonExistentId(int customerId) {
        CartClient cartClient = new CartClient();
        List<CartItem> cartItemList = new ArrayList<>();
        Cookies sessionCookies = new Cookies();
        Response response = cartClient.replaceCartContents(customerId, cartItemList, sessionCookies);
        response.then()
                .statusCode(HttpStatus.SC_NOT_FOUND);
        assertThat(response.jsonPath().getString("error.info"))
                .as("Error message for non-existent customer should be correct")
                .isEqualTo("Not found.");
    }
}
