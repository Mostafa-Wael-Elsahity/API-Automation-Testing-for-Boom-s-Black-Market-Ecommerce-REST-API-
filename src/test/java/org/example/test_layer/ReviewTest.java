package org.example.test_layer;

import io.qameta.allure.Description;
import io.qameta.allure.Story;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.POJOs.address.Address;
import org.example.POJOs.login.LoginUserRequest;
import org.example.POJOs.order.CreateOrderRequest;
import org.example.POJOs.review.CreateReviewRequest;
import org.example.POJOs.review.Review;
import org.example.clients.OrderClient;
import org.example.clients.ReviewClient;
import org.example.base.BaseTest;
import org.example.data_providers.AuthDataProvider;
import org.testng.annotations.Test;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReviewTest extends BaseTest {

    ReviewClient reviewClient = new ReviewClient();
    OrderClient orderClient = new OrderClient();

    private Response getLoggedInCustomer(String username, String password) {
        LoginUserRequest loginUserRequest = new LoginUserRequest()
                .setUsername(username)
                .setPassword(password);
        Response loginUserResponse = authUser.loginUser(loginUserRequest);
        loginUserResponse.then().statusCode(HttpStatus.SC_OK);
        return loginUserResponse;
    }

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

    private CreateOrderRequest createDummyOrderRequest(int customerId) {
        // get in stock Product id
        int productId = new ProductTest().getInStockProductId();
        Address shippingAddress = new Address()
                .setAddressLine1(faker.address().streetAddress())
                .setAddressLine2(faker.address().secondaryAddress())
                .setCity(faker.address().city())
                .setCounty(faker.address().state())
                .setPostCode(faker.address().zipCode());

        Address billingAddress = new Address()
                .setAddressLine1(faker.address().streetAddress())
                .setAddressLine2(faker.address().secondaryAddress())
                .setCity(faker.address().city())
                .setCounty(faker.address().state())
                .setPostCode(faker.address().zipCode());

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
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToCreateNewReviewSuccessfully(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        CreateOrderRequest createOrderRequest = createDummyOrderRequest(customerId);
        Response createOrderResponse = orderClient.createOrder(customerId, createOrderRequest, sessionCookies);
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");
        int productId = createOrderRequest.getItem().getProductId();

        Response getAllReviewsResponse = reviewClient.getAllReviews(sessionCookies);
        if (getAllReviewsResponse.statusCode() == HttpStatus.SC_OK) {
            List<Review> existingReviews = getAllReviewsResponse.jsonPath().getList("reviews", Review.class);
            for (Review review : existingReviews) {
                if (review.getCustomerId() == customerId && review.getProductId() == productId) {
                    reviewClient.deleteReview(review.getId(), sessionCookies)
                            .then().statusCode(anyOf(equalTo(HttpStatus.SC_NO_CONTENT), equalTo(HttpStatus.SC_OK)));
                    break;
                }
            }
        }

        CreateReviewRequest createReviewRequest = createDummyReviewRequest(customerId, productId, orderId);

        Response createReviewResponse = reviewClient.createReview(createReviewRequest, sessionCookies);
        createReviewResponse.then().statusCode(HttpStatus.SC_CREATED);
//        createReviewResponse.then().body("newReview.customerId", equalTo(customerId));
//        createReviewResponse.then().body("newReview.productId", equalTo(productId));
//        createReviewResponse.then().body("newReview.orderId", equalTo(orderId));
//        createReviewResponse.then().body("newReview.title", equalTo(createReviewRequest.getTitle()));
//        createReviewResponse.then().body("newReview.body", equalTo(createReviewRequest.getBody()));
//        createReviewResponse.then().body("newReview.recommend", nullValue()); // Expect null for recommend
//        createReviewResponse.then().body("newReview.rating", equalTo(createReviewRequest.getRating()));
//        createReviewResponse.then().body("newReview.customer.username", notNullValue());
//        createReviewResponse.then().body("newReview.product.id", equalTo(productId));
    }

    @Story("Review")
    @Description("Authorized user should be able to retrieve all reviews for a product")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToRetrieveAllReviewsSuccessfully(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        CreateOrderRequest createOrderRequest = createDummyOrderRequest(customerId);
        Response createOrderResponse = orderClient.createOrder(customerId, createOrderRequest, sessionCookies);
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED); // Assert order creation success
        int orderId = createOrderResponse.jsonPath().getInt("id");
        int productId = createOrderRequest.getItem().getProductId();

        Response getAllReviewsBeforeCreationResponse = reviewClient.getAllReviews(sessionCookies);
        if (getAllReviewsBeforeCreationResponse.statusCode() == HttpStatus.SC_OK) {
            List<Review> existingReviews = getAllReviewsBeforeCreationResponse.jsonPath().getList("reviews", Review.class);
            for (Review review : existingReviews) {
                if (review.getCustomerId() == customerId && review.getProductId() == productId) {
                    reviewClient.deleteReview(review.getId(), sessionCookies)
                            .then().statusCode(anyOf(equalTo(HttpStatus.SC_NO_CONTENT), equalTo(HttpStatus.SC_OK)));
                    break;
                }
            }
        }
        CreateReviewRequest createReviewRequest = createDummyReviewRequest(customerId, productId, orderId);
        reviewClient.createReview(createReviewRequest, sessionCookies)
                .then().statusCode(HttpStatus.SC_CREATED);

        Response getAllReviewsResponse = reviewClient.getAllReviews(sessionCookies);
        getAllReviewsResponse.then().statusCode(HttpStatus.SC_OK);
        List<Review> reviews = getAllReviewsResponse.jsonPath().getList("reviews", Review.class);
        assertThat(reviews, not(empty()));
        assertThat(reviews.get(0).getProductId(), equalTo(productId));
    }

    @Story("Review")
    @Description("get all reviews for specific product")
    @Test
    public void shouldBeAbleToRetrieveAllReviewsForSpecificProduct(){
        Response getAllReviewsResponse = reviewClient.getAllReviewsForASpecificProduct(1, new Cookies());
        getAllReviewsResponse.then().statusCode(HttpStatus.SC_OK);
        List<Review> reviews = getAllReviewsResponse.jsonPath().getList("reviews", Review.class);
    }

    @Story("Review")
    @Description("User can't make more than one review per product")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void unableToMakeMoreThanOneReviewPerProduct(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        CreateOrderRequest createOrderRequest = createDummyOrderRequest(customerId);
        Response createOrderResponse = orderClient.createOrder(customerId, createOrderRequest, sessionCookies);
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");
        int productId = createOrderRequest.getItem().getProductId();

        Response getAllReviewsResponse = reviewClient.getAllReviews(sessionCookies);
        if (getAllReviewsResponse.statusCode() == HttpStatus.SC_OK) {
            List<Review> existingReviews = getAllReviewsResponse.jsonPath().getList("reviews", Review.class);
            for (Review review : existingReviews) {
                if (review.getCustomerId() == customerId && review.getProductId() == productId) {
                    reviewClient.deleteReview(review.getId(), sessionCookies)
                            .then().statusCode(anyOf(equalTo(HttpStatus.SC_NO_CONTENT), equalTo(HttpStatus.SC_OK)));
                    break;
                }
            }
        }

        CreateReviewRequest firstReviewRequest = createDummyReviewRequest(customerId, productId, orderId);
        Response firstReviewResponse = reviewClient.createReview(firstReviewRequest, sessionCookies); // Pass customerId
        firstReviewResponse.then().statusCode(HttpStatus.SC_CREATED);

        CreateReviewRequest secondReviewRequest = createDummyReviewRequest(customerId, productId, orderId);
        Response secondReviewResponse = reviewClient.createReview(secondReviewRequest, sessionCookies); // Pass customerId

        secondReviewResponse.then().statusCode(HttpStatus.SC_BAD_REQUEST);
        secondReviewResponse.then().body("error.info", equalTo("Cannot post multiple reviews for the same product."));
    }

    @Story("Review")
    @Description("Authorized user should be able to delete a review by ID")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToDeleteReviewSuccessfully(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        CreateOrderRequest createOrderRequest = createDummyOrderRequest(customerId);
        Response createOrderResponse = orderClient.createOrder(customerId, createOrderRequest, sessionCookies);
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");
        int productId = createOrderRequest.getItem().getProductId();

        Response getAllReviewsBeforeCreationResponse = reviewClient.getAllReviews(sessionCookies); // Pass productId
        if (getAllReviewsBeforeCreationResponse.statusCode() == HttpStatus.SC_OK) {
            List<Review> existingReviews = getAllReviewsBeforeCreationResponse.jsonPath().getList("reviews", Review.class);
            for (Review review : existingReviews) {
                if (review.getCustomerId() == customerId && review.getProductId() == productId) {
                    reviewClient.deleteReview(review.getId(), sessionCookies)
                            .then().statusCode(anyOf(equalTo(HttpStatus.SC_NO_CONTENT), equalTo(HttpStatus.SC_OK)));
                    break;
                }
            }
        }
        CreateReviewRequest createReviewRequest = createDummyReviewRequest(customerId, productId, orderId);
        Response createReviewResponse = reviewClient.createReview(createReviewRequest, sessionCookies);
        createReviewResponse.then().statusCode(HttpStatus.SC_CREATED);
        int reviewId = createReviewResponse.jsonPath().getInt("newReview.id");

        Response deleteReviewResponse = reviewClient.deleteReview(reviewId, sessionCookies);
        deleteReviewResponse.then().statusCode(HttpStatus.SC_OK);

        Response getDeletedReviewResponse = reviewClient.getReviewById(reviewId, sessionCookies);
        getDeletedReviewResponse.then().statusCode(HttpStatus.SC_NOT_FOUND);
    }

    @Story("Review")
    @Description("Authorized user should be able to retrieve a single review by ID")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToRetrieveSingleReviewSuccessfully(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        CreateOrderRequest createOrderRequest = createDummyOrderRequest(customerId);
        Response createOrderResponse = orderClient.createOrder(customerId, createOrderRequest, sessionCookies);
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");
        int productId = createOrderRequest.getItem().getProductId();

        Response getAllReviewsBeforeCreationResponse = reviewClient.getAllReviews(sessionCookies); // Pass productId
        if (getAllReviewsBeforeCreationResponse.statusCode() == HttpStatus.SC_OK) {
            List<Review> existingReviews = getAllReviewsBeforeCreationResponse.jsonPath().getList("reviews", Review.class);
            for (Review review : existingReviews) {
                if (review.getCustomerId() == customerId && review.getProductId() == productId) {
                    reviewClient.deleteReview(review.getId(), sessionCookies)
                            .then().statusCode(anyOf(equalTo(HttpStatus.SC_NO_CONTENT), equalTo(HttpStatus.SC_OK)));
                    break;
                }
            }
        }
        CreateReviewRequest createReviewRequest = createDummyReviewRequest(customerId, productId, orderId);
        Response createReviewResponse = reviewClient.createReview(createReviewRequest, sessionCookies); // Pass customerId
        createReviewResponse.then().statusCode(HttpStatus.SC_CREATED);
        int reviewId = createReviewResponse.jsonPath().getInt("newReview.id");

        Response getSingleReviewResponse = reviewClient.getReviewById(reviewId, sessionCookies); // Corrected method name
        getSingleReviewResponse.then().statusCode(HttpStatus.SC_OK);
        Review review = getSingleReviewResponse.as(Review.class);        assertThat(review.getId(), equalTo(reviewId));
        assertThat(review.getCustomerId(), equalTo(customerId));
        assertThat(review.getProductId(), equalTo(productId));
    }

    // Sad path examples
    @Story("Review")
    @Description("Unauthorized user should not be able to create a review")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToCreateReviewAsUnauthorizedUser(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies unauthorizedCookies = new Cookies();

        CreateOrderRequest createOrderRequest = createDummyOrderRequest(customerId);
        Response createOrderResponse = orderClient.createOrder(customerId, createOrderRequest, loggedInUser.getDetailedCookies());
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");
        int productId = createOrderRequest.getItem().getProductId();

        Response getAllReviewsResponse = reviewClient.getAllReviews(loggedInUser.getDetailedCookies()); // Pass productId
        if (getAllReviewsResponse.statusCode() == HttpStatus.SC_OK) {
            List<Review> existingReviews = getAllReviewsResponse.jsonPath().getList("reviews", Review.class);
            for (Review review : existingReviews) {
                if (review.getCustomerId() == customerId && review.getProductId() == productId) {
                    reviewClient.deleteReview(review.getId(), loggedInUser.getDetailedCookies())
                            .then().statusCode(anyOf(equalTo(HttpStatus.SC_NO_CONTENT), equalTo(HttpStatus.SC_OK)));
                    break;
                }
            }
        }

        CreateReviewRequest createReviewRequest = createDummyReviewRequest(customerId, productId, orderId);

        Response createReviewResponse = reviewClient.createReview(createReviewRequest, unauthorizedCookies); // Pass customerId
        createReviewResponse.then().statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR);
        createReviewResponse.then().body("error.info", equalTo("Cannot read properties of undefined (reading 'user')"));
    }

    @Story("Review")
    @Description("Unauthorized user should not be able to retrieve all reviews")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToRetrieveAllReviewsAsUnauthorizedUser(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies unauthorizedCookies = new Cookies();

        CreateOrderRequest createOrderRequest = createDummyOrderRequest(customerId);
        Response createOrderResponse = orderClient.createOrder(customerId, createOrderRequest, loggedInUser.getDetailedCookies());
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");
        int productId = createOrderRequest.getItem().getProductId();

        Response getAllReviewsResponse = reviewClient.getAllReviews(unauthorizedCookies); // Pass productId
        getAllReviewsResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);
        getAllReviewsResponse.then().body("error.info", equalTo("Unauthorized"));
    }

    @Story("Review")
    @Description("Unauthorized user should not be able to retrieve a single review")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToRetrieveSingleReviewAsUnauthorizedUser(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        CreateOrderRequest createOrderRequest = createDummyOrderRequest(customerId);
        Response createOrderResponse = orderClient.createOrder(customerId, createOrderRequest, sessionCookies);
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");
        int productId = createOrderRequest.getItem().getProductId();

        Response getAllReviewsBeforeCreationResponse = reviewClient.getAllReviews(sessionCookies); // Pass productId
        if (getAllReviewsBeforeCreationResponse.statusCode() == HttpStatus.SC_OK) {
            List<Review> existingReviews = getAllReviewsBeforeCreationResponse.jsonPath().getList("reviews", Review.class);
            for (Review review : existingReviews) {
                if (review.getCustomerId() == customerId && review.getProductId() == productId) {
                    reviewClient.deleteReview(review.getId(), sessionCookies)
                            .then().statusCode(anyOf(equalTo(HttpStatus.SC_NO_CONTENT), equalTo(HttpStatus.SC_OK)));
                    break;
                }
            }
        }
        CreateReviewRequest createReviewRequest = createDummyReviewRequest(customerId, productId, orderId);
        Response createReviewResponse = reviewClient.createReview(createReviewRequest, sessionCookies); // Pass customerId
        createReviewResponse.then().statusCode(HttpStatus.SC_CREATED);
        int reviewId = createReviewResponse.jsonPath().getInt("newReview.id");

        Cookies unauthorizedCookies = new Cookies();

        Response getSingleReviewResponse = reviewClient.getReviewById(reviewId, unauthorizedCookies);
        getSingleReviewResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);
        getSingleReviewResponse.then().body("error.info", equalTo("Unauthorized"));
    }

    @Story("Review")
    @Description("Unauthorized user should not be able to delete a review")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToDeleteReviewAsUnauthorizedUser(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        CreateOrderRequest createOrderRequest = createDummyOrderRequest(customerId);
        Response createOrderResponse = orderClient.createOrder(customerId, createOrderRequest, sessionCookies);
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");
        int productId = createOrderRequest.getItem().getProductId();

        // Clean up any existing review for this customer and product
        Response getAllReviewsBeforeCreationResponse = reviewClient.getAllReviews(sessionCookies); // Pass productId
        if (getAllReviewsBeforeCreationResponse.statusCode() == HttpStatus.SC_OK) {
            List<Review> existingReviews = getAllReviewsBeforeCreationResponse.jsonPath().getList("reviews", Review.class);
            for (Review review : existingReviews) {
                if (review.getCustomerId() == customerId && review.getProductId() == productId) {
                    reviewClient.deleteReview(review.getId(), sessionCookies)
                            .then().statusCode(anyOf(equalTo(HttpStatus.SC_NO_CONTENT), equalTo(HttpStatus.SC_OK)));
                    break;
                }
            }
        }
        CreateReviewRequest createReviewRequest = createDummyReviewRequest(customerId, productId, orderId);
        Response createReviewResponse = reviewClient.createReview(createReviewRequest, sessionCookies); // Pass customerId
        createReviewResponse.then().statusCode(HttpStatus.SC_CREATED);
        int reviewId = createReviewResponse.jsonPath().getInt("newReview.id");

        Cookies unauthorizedCookies = new Cookies();

        Response deleteReviewResponse = reviewClient.deleteReview(reviewId, unauthorizedCookies);
        deleteReviewResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);
        deleteReviewResponse.then().body("error.info", equalTo("Unauthorized"));
    }

    @Story("Review")
    @Description("Should not be able to retrieve a non-existent review")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToRetrieveNonExistentReview(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        int nonExistentReviewId = 99999;

        Response getSingleReviewResponse = reviewClient.getReviewById(nonExistentReviewId, sessionCookies);
        getSingleReviewResponse.then().statusCode(HttpStatus.SC_NOT_FOUND);
        getSingleReviewResponse.then().body("error.info", equalTo("Not found."));
    }

    @Story("Review")
    @Description("Should not be able to delete a non-existent review")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToDeleteNonExistentReview(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        int nonExistentReviewId = 99999;

        Response deleteReviewResponse = reviewClient.deleteReview(nonExistentReviewId, sessionCookies);
        deleteReviewResponse.then().statusCode(HttpStatus.SC_NOT_FOUND);
        deleteReviewResponse.then().body("error.info", equalTo("Not found."));
    }
}
