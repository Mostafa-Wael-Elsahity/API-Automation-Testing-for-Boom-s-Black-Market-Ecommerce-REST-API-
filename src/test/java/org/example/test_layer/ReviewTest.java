package org.example.test_layer;

import io.qameta.allure.*;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.POJOs.address.Address;
import org.example.POJOs.login.LoginUserRequest;
import org.example.POJOs.order.CreateOrderRequest;
import org.example.POJOs.review.CreateReviewRequest;
import org.example.POJOs.review.Review;
import org.example.base.BaseTest;
import org.example.clients.OrderClient;
import org.example.clients.ReviewClient;
import org.example.context.auth.AuthContext;
import org.example.data_providers.AuthDataProvider;
import org.testng.annotations.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("E-commerce")
@Feature("Review")
public class ReviewTest extends BaseTest {

    ReviewClient reviewClient = new ReviewClient();
    OrderClient orderClient = new OrderClient();

    private CreateReviewRequest createDummyReviewRequest(int customerId, int productId, int orderId) {
        return new CreateReviewRequest()
                .setCustomerId(customerId)
                .setProductId(productId)
                .setOrderId(orderId)
                .setTitle(faker.lorem().sentence())
                .setBody(faker.lorem().paragraph())
                .setRecommend(faker.bool().bool())
                .setRating(faker.number().numberBetween(1, 5));
    }

    private CreateOrderRequest createDummyOrderRequest() {
        // get in stock Product id
        int productId = new ProductTest().getInStockProductId();
        Address shippingAddress = new AddressTest().createAddress();

        Address billingAddress = new AddressTest().createAddress();
        org.example.POJOs.order.OrderItem orderItem = new org.example.POJOs.order.OrderItem()
                .setProductId(productId)
                .setPrice(10.00)
                .setQuantity(1);

        return new CreateOrderRequest()
                .setShippingAddress(shippingAddress)
                .setBillingAddress(billingAddress)
                .setStatus("completed")
                .setPaymentMethod("Card")
                .setTotal(orderItem.getPrice() * orderItem.getQuantity())
                .setItem(orderItem);
    }

    @Story("Review")
    @Description("Authorized user should be able to create a new review")
    @Severity(SeverityLevel.CRITICAL)
    @Test(priority = 1, groups = {"smoke", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToCreateNewReviewSuccessfully(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        CreateOrderRequest createOrderRequest = createDummyOrderRequest();
        Response createOrderResponse = orderClient.createOrder(AuthContext.getCustomerId(), createOrderRequest, AuthContext.getSessionCookies());
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");
        int productId = createOrderRequest.getItem().getProductId();

        CreateReviewRequest createReviewRequest = createDummyReviewRequest(AuthContext.getCustomerId(), productId, orderId);

        Response createReviewResponse = reviewClient.createReview(createReviewRequest, AuthContext.getSessionCookies());
        createReviewResponse.then().statusCode(HttpStatus.SC_CREATED);
    }

    @Story("Review")
    @Description("Authorized user should be able to retrieve all reviews for a product")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 2, groups = {"sanity", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToRetrieveAllReviewsSuccessfully(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        CreateOrderRequest createOrderRequest = createDummyOrderRequest();
        Response createOrderResponse = orderClient.createOrder(AuthContext.getCustomerId(), createOrderRequest, AuthContext.getSessionCookies());
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");
        int productId = createOrderRequest.getItem().getProductId();

        CreateReviewRequest createReviewRequest = createDummyReviewRequest(AuthContext.getCustomerId(), productId, orderId);
        reviewClient.createReview(createReviewRequest, AuthContext.getSessionCookies())
                .then().statusCode(HttpStatus.SC_CREATED);

        Response getAllReviewsResponse = reviewClient.getAllReviews(AuthContext.getSessionCookies());
        getAllReviewsResponse.then().statusCode(HttpStatus.SC_OK);
        List<Review> reviews = getAllReviewsResponse.jsonPath().getList("reviews", Review.class);
        assertThat(reviews).as("List of reviews should not be empty").isNotEmpty();
        assertThat(reviews.get(0).getProductId())
                .as("Product ID in the retrieved review should match the created review's product ID")
                .isEqualTo(productId);
    }

    @Story("Review")
    @Description("get all reviews for specific product")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 3, groups = {"sanity", "regression"})
    public void shouldBeAbleToRetrieveAllReviewsForSpecificProduct() {
        Response getAllReviewsResponse = reviewClient.getAllReviewsForASpecificProduct(1, new Cookies());
        getAllReviewsResponse.then().statusCode(HttpStatus.SC_OK);
    }

    @Story("Review")
    @Description("User can't make more than one review per product")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 4, groups = {"regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void unableToMakeMoreThanOneReviewPerProduct(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        CreateOrderRequest createOrderRequest = createDummyOrderRequest();
        Response createOrderResponse = orderClient.createOrder(AuthContext.getCustomerId(), createOrderRequest, AuthContext.getSessionCookies());
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");
        int productId = createOrderRequest.getItem().getProductId();

        CreateReviewRequest firstReviewRequest = createDummyReviewRequest(AuthContext.getCustomerId(), productId, orderId);
        Response firstReviewResponse = reviewClient.createReview(firstReviewRequest, AuthContext.getSessionCookies());
        firstReviewResponse.then().statusCode(HttpStatus.SC_CREATED);

        CreateReviewRequest secondReviewRequest = createDummyReviewRequest(AuthContext.getCustomerId(), productId, orderId);
        Response secondReviewResponse = reviewClient.createReview(secondReviewRequest, AuthContext.getSessionCookies());

        secondReviewResponse.then().statusCode(HttpStatus.SC_BAD_REQUEST);
        assertThat(secondReviewResponse.jsonPath().getString("error.info"))
                .as("Error message for multiple reviews should be correct")
                .isEqualTo("Cannot post multiple reviews for the same product.");
    }

    @Story("Review")
    @Description("Authorized user should be able to delete a review by ID")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 5, groups = {"sanity", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToDeleteReviewSuccessfully(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        CreateOrderRequest createOrderRequest = createDummyOrderRequest();
        Response createOrderResponse = orderClient.createOrder(AuthContext.getCustomerId(), createOrderRequest, AuthContext.getSessionCookies());
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");
        int productId = createOrderRequest.getItem().getProductId();

        CreateReviewRequest createReviewRequest = createDummyReviewRequest(AuthContext.getCustomerId(), productId, orderId);
        Response createReviewResponse = reviewClient.createReview(createReviewRequest, AuthContext.getSessionCookies());
        createReviewResponse.then().statusCode(HttpStatus.SC_CREATED);
        int reviewId = createReviewResponse.jsonPath().getInt("newReview.id");

        Response deleteReviewResponse = reviewClient.deleteReview(reviewId, AuthContext.getSessionCookies());
        deleteReviewResponse.then().statusCode(HttpStatus.SC_OK);

        Response getDeletedReviewResponse = reviewClient.getReviewById(reviewId, AuthContext.getSessionCookies());
        getDeletedReviewResponse.then().statusCode(HttpStatus.SC_NOT_FOUND);
    }

    @Story("Review")
    @Description("Authorized user should be able to retrieve a single review by ID")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 6, groups = {"sanity", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToRetrieveSingleReviewSuccessfully(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        CreateOrderRequest createOrderRequest = createDummyOrderRequest();
        Response createOrderResponse = orderClient.createOrder(AuthContext.getCustomerId(), createOrderRequest, AuthContext.getSessionCookies());
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");
        int productId = createOrderRequest.getItem().getProductId();

        CreateReviewRequest createReviewRequest = createDummyReviewRequest(AuthContext.getCustomerId(), productId, orderId);
        Response createReviewResponse = reviewClient.createReview(createReviewRequest, AuthContext.getSessionCookies());
        createReviewResponse.then().statusCode(HttpStatus.SC_CREATED);
        int reviewId = createReviewResponse.jsonPath().getInt("newReview.id");

        Response getSingleReviewResponse = reviewClient.getReviewById(reviewId, AuthContext.getSessionCookies());
        getSingleReviewResponse.then().statusCode(HttpStatus.SC_OK);
        Review review = getSingleReviewResponse.as(Review.class);
        assertThat(review.getId())
                .as("Retrieved review ID should match the created review ID")
                .isEqualTo(reviewId);
        assertThat(review.getCustomerId())
                .as("Customer ID in the retrieved review should match the logged-in user's ID")
                .isEqualTo(AuthContext.getCustomerId());
        assertThat(review.getProductId())
                .as("Product ID in the retrieved review should match the created review's product ID")
                .isEqualTo(productId);
    }

    // Sad path examples
    @Story("Review")
    @Description("Unauthorized user should not be able to create a review")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 7, groups = {"regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToCreateReviewAsUnauthorizedUser(String username, String password) {
        new AuthTests().successfullyLogin(username, password);
        Cookies unauthorizedCookies = new Cookies();

        CreateOrderRequest createOrderRequest = createDummyOrderRequest();
        Response createOrderResponse = orderClient.createOrder(AuthContext.getCustomerId(), createOrderRequest, AuthContext.getSessionCookies());
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");
        int productId = createOrderRequest.getItem().getProductId();

        CreateReviewRequest createReviewRequest = createDummyReviewRequest(AuthContext.getCustomerId(), productId, orderId);

        Response createReviewResponse = reviewClient.createReview(createReviewRequest, unauthorizedCookies);
        createReviewResponse.then().statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR);
        assertThat(createReviewResponse.jsonPath().getString("error.info"))
                .as("Error message for unauthorized review creation should be correct")
                .isEqualTo("Cannot read properties of undefined (reading 'user')");
    }

    @Story("Review")
    @Description("Unauthorized user should not be able to retrieve all reviews")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 8, groups = {"regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToRetrieveAllReviewsAsUnauthorizedUser(String username, String password) {
        new AuthTests().successfullyLogin(username, password);
        Cookies unauthorizedCookies = new Cookies();

        CreateOrderRequest createOrderRequest = createDummyOrderRequest();
        orderClient.createOrder(AuthContext.getCustomerId(), createOrderRequest, AuthContext.getSessionCookies())
                .then().statusCode(HttpStatus.SC_CREATED);

        Response getAllReviewsResponse = reviewClient.getAllReviews(unauthorizedCookies);
        getAllReviewsResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);
        assertThat(getAllReviewsResponse.jsonPath().getString("error.info"))
                .as("Error message for unauthorized review retrieval should be correct")
                .isEqualTo("Unauthorized");
    }

    @Story("Review")
    @Description("Unauthorized user should not be able to retrieve a single review")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 9, groups = {"regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToRetrieveSingleReviewAsUnauthorizedUser(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        CreateOrderRequest createOrderRequest = createDummyOrderRequest();
        Response createOrderResponse = orderClient.createOrder(AuthContext.getCustomerId(), createOrderRequest, AuthContext.getSessionCookies());
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");
        int productId = createOrderRequest.getItem().getProductId();

        CreateReviewRequest createReviewRequest = createDummyReviewRequest(AuthContext.getCustomerId(), productId, orderId);
        Response createReviewResponse = reviewClient.createReview(createReviewRequest, AuthContext.getSessionCookies());
        createReviewResponse.then().statusCode(HttpStatus.SC_CREATED);
        int reviewId = createReviewResponse.jsonPath().getInt("newReview.id");

        Cookies unauthorizedCookies = new Cookies();

        Response getSingleReviewResponse = reviewClient.getReviewById(reviewId, unauthorizedCookies);
        getSingleReviewResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);
        assertThat(getSingleReviewResponse.jsonPath().getString("error.info"))
                .as("Error message for unauthorized review retrieval should be correct")
                .isEqualTo("Unauthorized");
    }

    @Story("Review")
    @Description("Unauthorized user should not be able to delete a review")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 10, groups = {"regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToDeleteReviewAsUnauthorizedUser(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        CreateOrderRequest createOrderRequest = createDummyOrderRequest();
        Response createOrderResponse = orderClient.createOrder(AuthContext.getCustomerId(), createOrderRequest, AuthContext.getSessionCookies());
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");
        int productId = createOrderRequest.getItem().getProductId();

        CreateReviewRequest createReviewRequest = createDummyReviewRequest(AuthContext.getCustomerId(), productId, orderId);
        Response createReviewResponse = reviewClient.createReview(createReviewRequest, AuthContext.getSessionCookies());
        createReviewResponse.then().statusCode(HttpStatus.SC_CREATED);
        int reviewId = createReviewResponse.jsonPath().getInt("newReview.id");

        Cookies unauthorizedCookies = new Cookies();

        Response deleteReviewResponse = reviewClient.deleteReview(reviewId, unauthorizedCookies);
        deleteReviewResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);
        assertThat(deleteReviewResponse.jsonPath().getString("error.info"))
                .as("Error message for unauthorized review deletion should be correct")
                .isEqualTo("Unauthorized");
    }

    @Story("Review")
    @Description("Should not be able to retrieve a non-existent review")
    @Severity(SeverityLevel.MINOR)
    @Test(priority = 11, groups = {"regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToRetrieveNonExistentReview(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        int nonExistentReviewId = 99999;

        Response getSingleReviewResponse = reviewClient.getReviewById(nonExistentReviewId, AuthContext.getSessionCookies());
        getSingleReviewResponse.then().statusCode(HttpStatus.SC_NOT_FOUND);
        assertThat(getSingleReviewResponse.jsonPath().getString("error.info"))
                .as("Error message for non-existent review should be correct")
                .isEqualTo("Not found.");
    }

    @Story("Review")
    @Description("Should not be able to delete a non-existent review")
    @Severity(SeverityLevel.MINOR)
    @Test(priority = 12, groups = {"regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToDeleteNonExistentReview(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        int nonExistentReviewId = 99999;

        Response deleteReviewResponse = reviewClient.deleteReview(nonExistentReviewId, AuthContext.getSessionCookies());
        deleteReviewResponse.then().statusCode(HttpStatus.SC_NOT_FOUND);
        assertThat(deleteReviewResponse.jsonPath().getString("error.info"))
                .as("Error message for non-existent review deletion should be correct")
                .isEqualTo("Not found.");
    }
}
