package org.example.test_layer;

import com.github.javafaker.Faker;
import io.qameta.allure.Description;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.POJOs.error.ErrorResponse;
import org.example.POJOs.review.CreateReviewRequest;
import org.example.POJOs.review.GetCustomerReviewsResponse;
import org.example.POJOs.review.GetProductReviewsResponse;
import org.example.base.BaseTest;
import org.example.clients.ReviewClient;
import org.example.data_providers.ProductDataProvider;
import org.example.data_providers.ReviewDataProvider;
import org.example.util.PropertiesReader;
import org.testng.annotations.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

public class ReviewTest extends BaseTest {

    @Story("Get All Reviews For A Specific Product")
    @Description("Should be able to get all reviews for a specific product successfully")
    @Test(dataProvider = "existProductIds", dataProviderClass = ProductDataProvider.class)
    public void shouldBeAbleToGetAllReviewsForASpecificProductSuccessfully(int productId) {
        ReviewClient reviewClient = new ReviewClient();
        Response response = reviewClient.getAllReviewsForASpecificProduct(productId);
        GetProductReviewsResponse getProductReviewsResponse = response.as(GetProductReviewsResponse.class);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.SC_OK));
        assertThat(getProductReviewsResponse.getReviews().get(0).getProduct().getId(), equalTo(productId));
    }

    @Story("Get All Reviews For A Specific Product")
    @Description("Should not be able to get all reviews for a non-existent product")
    @Test(dataProvider = "nonExistProductIds", dataProviderClass = ProductDataProvider.class)
    public void shouldNotBeAbleToGetAllReviewsForANonExistentProduct(int productId) {
        ReviewClient reviewClient = new ReviewClient();
        Response response = reviewClient.getAllReviewsForASpecificProduct(productId);
        ErrorResponse errorResponse = response.as(ErrorResponse.class);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.SC_NOT_FOUND));
        assertThat(errorResponse.getError().getInfo(), equalTo("Not found."));
    }

    @Story("Get All Reviews For A Specific Customer")
    @Description("Should be able to get all reviews posted by a specific customer successfully")
    @Test(dataProvider = "existCustomerIds", dataProviderClass = ProductDataProvider.class)
    public void shouldBeAbleToGetAllReviewsPostedByASpecificCustomerSuccessfully(int customerId) {
        ReviewClient reviewClient = new ReviewClient();
        Response response = reviewClient.getAllReviewsPostedByACustomer(customerId);
        GetCustomerReviewsResponse getCustomerReviewsResponse = response.as(GetCustomerReviewsResponse.class);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.SC_OK));
        assertThat(getCustomerReviewsResponse.getCustomer().getId(), equalTo(customerId));
    }

    @Story("Get All Reviews For A Specific Customer")
    @Description("Should not be able to get all reviews posted by a non-existent customer")
    @Test(dataProvider = "nonExistCustomerIds", dataProviderClass = ProductDataProvider.class)
    public void shouldNotBeAbleToGetAllReviewsPostedByANonExistentCustomer(int customerId) {
        ReviewClient reviewClient = new ReviewClient();
        Response response = reviewClient.getAllReviewsPostedByACustomer(customerId);
        ErrorResponse errorResponse = response.as(ErrorResponse.class);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.SC_NOT_FOUND));
        assertThat(errorResponse.getError().getInfo(), equalTo("Not found."));
    }

    @Story("Get All Reviews")
    @Description("Should be able to get all reviews successfully")
    @Test
    public void getAllReviews(){
        ReviewClient reviewClient = new ReviewClient();
        Response response = reviewClient.getAllReviews();
        GetProductReviewsResponse getProductReviewsResponse = response.as(GetProductReviewsResponse.class);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.SC_OK));
        assertThat(getProductReviewsResponse.getReviews().get(0).getProduct().getId(), equalTo(8));
    }

    @Story("Get a specific review")
    @Description("Should be able to get a specific review using review ID from properties file")
    @Test(dataProvider = "existReviewIds", dataProviderClass = ReviewDataProvider.class)
    public void shouldBeAbleToGetASpecificReviewUsingProperty(int reviewId) {
        ReviewClient reviewClient = new ReviewClient();
        Response response = reviewClient.getReviewById(reviewId);
        GetProductReviewsResponse getProductReviewsResponse = response.as(GetProductReviewsResponse.class);
        response.then().log().all().statusCode(HttpStatus.SC_OK);
    }

    @Story("Get a specific review")
    @Description("Should not be able to get a specific review using a non-existent review ID")
    @Test(dataProvider = "nonExistReviewIds", dataProviderClass = ReviewDataProvider.class)
    public void shouldNotBeAbleToGetASpecificReviewUsingNonExistentReviewId(int reviewId) {
        ReviewClient reviewClient = new ReviewClient();
        Response response = reviewClient.getReviewById(reviewId);
        ErrorResponse errorResponse = response.as(ErrorResponse.class);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.SC_NOT_FOUND));
        assertThat(errorResponse.getError().getInfo(), equalTo("Not found."));
    }

    @Story("Create Review")
    @Description("Should be able to create a review for a product using product ID from properties file")
    @Test
    public void shouldBeAbleToCreateReviewUsingProperty() {
        Faker faker = new Faker();
        int productId = Integer.parseInt(PropertiesReader.getProperty("productId"));
        int customerId = Integer.parseInt(PropertiesReader.getProperty("customerId"));
        CreateReviewRequest newReview = new CreateReviewRequest()
                .setProductId(productId)
                .setCustomerId(customerId)
                .setOrderId(32)
                .setTitle(faker.lorem().sentence())
                .setBody(faker.lorem().paragraph())
                .setRecommend(faker.bool().bool())
                .setRating(faker.number().numberBetween(1, 5));
        ReviewClient reviewClient = new ReviewClient();
        Response response = reviewClient.createReview(newReview);
        response.then().log().all().statusCode(HttpStatus.SC_CREATED).onFailMessage("Cannot post multiple reviews for the same product.");
        if (response.getStatusCode() == HttpStatus.SC_CREATED) {
            int reviewId = response.jsonPath().getInt("newReview.id");
            PropertiesReader.setProperty("reviewId", String.valueOf(reviewId));
        }
    }

    @Story("Update Review")
    @Description("Should be able to update a review using review ID from properties file")
    @Test
    public void shouldBeAbleToUpdateReviewUsingProperty() {
        Faker faker = new Faker();
        int reviewId = Integer.parseInt(PropertiesReader.getProperty("reviewId"));
        CreateReviewRequest newReview = new CreateReviewRequest()
                .setId(reviewId)
                .setTitle(faker.lorem().sentence())
                .setBody(faker.lorem().paragraph())
                .setRecommend(faker.bool().bool())
                .setRating(faker.number().numberBetween(1, 5));
        ReviewClient reviewClient = new ReviewClient();
        Response response = reviewClient.updateReview(reviewId, newReview);
        response.then().log().all().statusCode(HttpStatus.SC_OK);
    }

    @Story("Update Review")
    @Description("Should not be able to update a review using a non-existent review ID")
    @Test
    public void shouldNotBeAbleToUpdateReviewUsingNonExistentReviewId() {
        Faker faker = new Faker();
        int reviewId = 1;
        CreateReviewRequest newReview = new CreateReviewRequest()
                .setId(reviewId)
                .setTitle(faker.lorem().sentence())
                .setBody(faker.lorem().paragraph())
                .setRecommend(faker.bool().bool())
                .setRating(faker.number().numberBetween(1, 5));
        ReviewClient reviewClient = new ReviewClient();
        Response response = reviewClient.updateReview(reviewId, newReview);
        response.then().log().all().statusCode(HttpStatus.SC_NOT_FOUND);
    }

    @Story("Delete Review")
    @Description("Should be able to delete a review using review ID from properties file")
    @Test
    public void shouldBeAbleToDeleteReviewUsingProperty() {
        int reviewId = PropertiesReader.getPropertyInt("reviewId");
        ReviewClient reviewClient = new ReviewClient();
        Response response = reviewClient.deleteReview(reviewId);
        response.then().log().all().statusCode(HttpStatus.SC_OK);
    }

    @Story("Delete Review")
    @Description("Should not be able to delete a review using a non-existent review ID")
    @Test
    public void shouldNotBeAbleToDeleteReviewUsingNonExistentReviewId(){
        int reviewId = 1;
        ReviewClient reviewClient = new ReviewClient();
        Response response = reviewClient.deleteReview(reviewId);
        response.then().log().all().statusCode(HttpStatus.SC_NOT_FOUND);
    }

    @Story("Delete Review")
    @Description("Should not be able to delete a review for another customer")
    @Test
    public void shouldNotBeAbleToDeleteReviewForAnotherCustomer(){
        int reviewId = PropertiesReader.getPropertyInt("reviewId");
        ReviewClient reviewClient = new ReviewClient();
        Response response = reviewClient.deleteReview(reviewId);
        response.then().log().all().statusCode(HttpStatus.SC_FORBIDDEN);
    }
}
