package org.example.clients;

import io.qameta.allure.Severity;
import io.qameta.allure.Step;
import io.restassured.http.Cookie;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import org.example.POJOs.review.CreateReviewRequest;
import org.example.base.BaseClient;
import org.example.core.Routes;
import org.example.core.SpecBuilder;
import org.example.util.PropertiesReader;

import static io.restassured.RestAssured.given;

public class ReviewClient extends BaseClient {

    @Step("Get all reviews for a specific product")
    public Response getAllReviewsForASpecificProduct(int productId) {
        return given(SpecBuilder.getRequestSpec())
                .pathParam("productId", productId)
                .when()
                .get(Routes.Get_ALL_REVIEWS_FOR_A_SPECIFIC_PRODUCT)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

    @Step("Get all reviews posted by a customer")
    public Response getAllReviewsPostedByACustomer(int customerId) {
        return given(SpecBuilder.getRequestSpec())
                .pathParam("customerId", customerId)
                .when()
                .get(Routes.GET_ALL_REVIEWS_POSTED_BY_A_CUSTOMER)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

    @Step("Get all reviews")
    public Response getAllReviews() {
        return given(SpecBuilder.getRequestSpec())
                .when()
                .get(Routes.GET_ALL_REVIEWS)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

    @Step("Get a specific review")
    public Response getReviewById(int reviewId){
        return given(SpecBuilder.getRequestSpec())
                .pathParam("reviewId", reviewId)
                .when()
                .get(Routes.GET_REVIEW_BY_ID)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }


    @Step("Create a new review")
    public Response createReview(CreateReviewRequest reviewRequest) {
        return given(SpecBuilder.getRequestSpecWithCookie())
                .body(reviewRequest)
                .when()
                .post(Routes.POST_A_NEW_REVIEW)
                .then()
                .extract()
                .response();
    }

    @Step("Update a review")
    public Response updateReview(int reviewId, CreateReviewRequest reviewRequest) {
        return given(SpecBuilder.getRequestSpecWithCookie())
                .pathParam("reviewId", reviewId)
                .body(reviewRequest)
                .when()
                .put(Routes.UPDATE_A_REVIEW)
                .then()
                .extract()
                .response();
    }

    @Step("Delete a review")
    public Response deleteReview(int reviewId) {
        return given(SpecBuilder.getRequestSpecWithCookie())
                .pathParam("reviewId", reviewId)
                .when()
                .delete(Routes.DELETE_A_REVIEW)
                .then()
                .extract()
                .response();
    }

}
