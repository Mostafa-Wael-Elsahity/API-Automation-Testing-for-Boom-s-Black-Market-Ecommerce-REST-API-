package org.example.test_layer;

import io.qameta.allure.*;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.POJOs.login.LoginUserRequest;
import org.example.POJOs.wishlist.UpdateWishlistRequest;
import org.example.base.BaseTest;
import org.example.clients.WishlistClient;
import org.example.context.auth.AuthContext;
import org.example.data_providers.AuthDataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("E-commerce")
@Feature("Wishlist")
public class WishlistTest extends BaseTest {

    WishlistClient wishlistClient = new WishlistClient();

    // happy path
    @Story("Wishlist")
    @Description("Authorized user should be able to add a product to their wishlist")
    @Severity(SeverityLevel.CRITICAL)
    @Test(priority = 1, groups = {"smoke", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToAddProductToWishlistSuccessfully(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        int productId = 1;

        List<UpdateWishlistRequest> requestList = new ArrayList<>();

        UpdateWishlistRequest request = new UpdateWishlistRequest();
        request.setProductId(productId);
        request.setCustomerId(AuthContext.getCustomerId());
        requestList.add(request);

        Response updateWishlistResponse = wishlistClient.updateCustomerWishlistItems(AuthContext.getCustomerId(), requestList, AuthContext.getSessionCookies());
        updateWishlistResponse.then().statusCode(HttpStatus.SC_OK);

        List<Integer> productIds = updateWishlistResponse.jsonPath().getList("wishlist.wishlistItems.product.id");
        assertThat(productIds)
                .as("Wishlist should contain the added product ID")
                .contains(productId);
    }

    @Story("Wishlist")
    @Description("Authorized user should be able to retrieve their wishlist")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 2, groups = {"sanity", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToRetrieveWishlistSuccessfully(String username, String password) {
        new AuthTests().successfullyLogin(username, password);
        Response getWishlistResponse = wishlistClient.getCustomerWishlistItems(AuthContext.getCustomerId(), AuthContext.getSessionCookies());
        getWishlistResponse.then().statusCode(HttpStatus.SC_OK);

        List<Integer> productIds = getWishlistResponse.jsonPath().getList("wishlist.wishlistItems.product.id");
        assertThat(productIds)
                .as("Retrieved wishlist should contain product ID 1")
                .contains(1);
    }

    // sad path
    @Story("Wishlist")
    @Description("Unauthorized user should not be able to update their wishlist")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 3, groups = {"regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToUpdateWishlistAsUnauthorizedUser(String username, String password) {
        new AuthTests().successfullyLogin(username, password);
        // Use empty cookies to simulate unauthorized access
        Cookies unauthorizedCookies = new Cookies();

        int productId = 1;

        List<UpdateWishlistRequest> requestList = new ArrayList<>();

        UpdateWishlistRequest request = new UpdateWishlistRequest();
        request.setProductId(productId);
        request.setCustomerId(AuthContext.getCustomerId());
        requestList.add(request);
        Response updateWishlistResponse = wishlistClient.updateCustomerWishlistItems(AuthContext.getCustomerId(), requestList, unauthorizedCookies);
        updateWishlistResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);

        assertThat(updateWishlistResponse.jsonPath().getString("error.info"))
                .as("Error message for unauthorized wishlist update should be correct")
                .isEqualTo("Unauthorized");
    }

    @Story("Wishlist")
    @Description("Unauthorized user should not be able to retrieve their wishlist")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 4, groups = {"regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToRetrieveWishlistAsUnauthorizedUser(String username, String password) {
        new AuthTests().successfullyLogin(username, password);
        // Use empty cookies to simulate unauthorized access
        Cookies unauthorizedCookies = new Cookies();

        Response getWishlistResponse = wishlistClient.getCustomerWishlistItems(AuthContext.getCustomerId(), unauthorizedCookies);
        getWishlistResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);

        assertThat(getWishlistResponse.jsonPath().getString("error.info"))
                .as("Error message for unauthorized wishlist retrieval should be correct")
                .isEqualTo("Unauthorized");
    }

    @Story("Wishlist")
    @Description("Should not be able to add a non-existent product to wishlist")
    @Severity(SeverityLevel.MINOR)
    @Test(priority = 5, groups = {"regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToAddNonExistentProductToWishlist(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        int productId = 1000;

        List<UpdateWishlistRequest> requestList = new ArrayList<>();

        UpdateWishlistRequest request = new UpdateWishlistRequest();
        request.setProductId(productId);
        request.setCustomerId(AuthContext.getCustomerId());
        requestList.add(request);
        Response updateWishlistResponse = wishlistClient.updateCustomerWishlistItems(AuthContext.getCustomerId(), requestList, AuthContext.getSessionCookies());
        updateWishlistResponse.then().statusCode(HttpStatus.SC_NOT_FOUND);

        assertThat(updateWishlistResponse.jsonPath().getString("error.info"))
                .as("Error message for non-existent product should be correct")
                .isEqualTo("Product with id " + productId + " does not exist.");
    }

}
