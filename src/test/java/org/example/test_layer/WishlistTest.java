package org.example.test_layer;

import com.github.javafaker.Faker;
import io.qameta.allure.Description;
import io.qameta.allure.Story;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.POJOs.login.LoginUserRequest;
import org.example.POJOs.wishlist.UpdateWishlistRequest;
import org.example.POJOs.wishlist.Wishlist;
import org.example.clients.WishlistClient;
import org.example.base.BaseTest;
import org.example.data_providers.AuthDataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WishlistTest extends BaseTest {

    WishlistClient wishlistClient = new WishlistClient();
    Faker faker = new Faker();

    private Response getLoggedInCustomer(String username, String password) {
        LoginUserRequest loginUserRequest = new LoginUserRequest()
                .setUsername(username)
                .setPassword(password);
        Response loginUserResponse = authUser.loginUser(loginUserRequest);
        loginUserResponse.then().statusCode(HttpStatus.SC_OK);
        return loginUserResponse;
    }

    // happy path
    @Story("Wishlist")
    @Description("Authorized user should be able to add a product to their wishlist")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToAddProductToWishlistSuccessfully(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        int productId = 1;

        List<UpdateWishlistRequest> requestList = new ArrayList<>();

        UpdateWishlistRequest request = new UpdateWishlistRequest();
        request.setProductId(productId);
        request.setCustomerId(customerId);
        requestList.add(request);

        Response updateWishlistResponse = wishlistClient.updateCustomerWishlistItems(customerId, requestList, sessionCookies);
        updateWishlistResponse.then().statusCode(HttpStatus.SC_OK);
        updateWishlistResponse.then().body("wishlist.wishlistItems.product.id", hasItem(productId));
    }

    @Story("Wishlist")
    @Description("Authorized user should be able to retrieve their wishlist")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToRetrieveWishlistSuccessfully(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();
        Response getWishlistResponse = wishlistClient.getCustomerWishlistItems(customerId, sessionCookies);
        getWishlistResponse.then().statusCode(HttpStatus.SC_OK);
        getWishlistResponse.then().body("wishlist.wishlistItems.product.id", hasItem(1));
    }

    // sad path
    @Story("Wishlist")
    @Description("Unauthorized user should not be able to update their wishlist")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToUpdateWishlistAsUnauthorizedUser(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        // Use empty cookies to simulate unauthorized access
        Cookies unauthorizedCookies = new Cookies();

        int productId = 1;

        List<UpdateWishlistRequest> requestList = new ArrayList<>();

        UpdateWishlistRequest request = new UpdateWishlistRequest();
        request.setProductId(productId);
        request.setCustomerId(customerId);
        requestList.add(request);
        Response updateWishlistResponse = wishlistClient.updateCustomerWishlistItems(customerId, requestList, unauthorizedCookies);
        updateWishlistResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);
        updateWishlistResponse.then().body("error.info", equalTo("Unauthorized"));
    }

    @Story("Wishlist")
    @Description("Unauthorized user should not be able to retrieve their wishlist")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToRetrieveWishlistAsUnauthorizedUser(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        // Use empty cookies to simulate unauthorized access
        Cookies unauthorizedCookies = new Cookies();

        Response getWishlistResponse = wishlistClient.getCustomerWishlistItems(customerId, unauthorizedCookies);
        getWishlistResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);
        getWishlistResponse.then().body("error.info", equalTo("Unauthorized"));
    }

    @Story("Wishlist")
    @Description("Should not be able to add a non-existent product to wishlist")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToAddNonExistentProductToWishlist(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        int productId = 1000;

        List<UpdateWishlistRequest> requestList = new ArrayList<>();

        UpdateWishlistRequest request = new UpdateWishlistRequest();
        request.setProductId(productId);
        request.setCustomerId(customerId);
        requestList.add(request);
        Response updateWishlistResponse = wishlistClient.updateCustomerWishlistItems(customerId, requestList, sessionCookies);
        updateWishlistResponse.then().statusCode(HttpStatus.SC_NOT_FOUND);
        updateWishlistResponse.then().body("error.info", equalTo("Product with id " + productId + " does not exist."));
    }

}
