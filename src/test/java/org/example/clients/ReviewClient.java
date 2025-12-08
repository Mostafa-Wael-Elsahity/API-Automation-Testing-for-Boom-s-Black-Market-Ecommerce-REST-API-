package org.example.clients;

import io.qameta.allure.Step;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import org.example.POJOs.review.CreateReviewRequest;
import org.example.core.Routes;
import org.example.core.SpecBuilder;

import static io.restassured.RestAssured.given;

public class ReviewClient{

    @Step("Get all reviews")
    public Response getAllReviews(Cookies sessionCookies) { // Added sessionCookies
        return given(SpecBuilder.getRequestSpec())
                .cookies(sessionCookies) // Added
                .when()
                .get(Routes.Reviews.GET_ALL)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

    @Step("Get all reviews for a specific product")
    public Response getAllReviewsForASpecificProduct(int productId, Cookies sessionCookies) { // Added sessionCookies
        return given(SpecBuilder.getRequestSpec())
                .pathParam("productId", productId)
                .cookies(sessionCookies) // Added cookies
                .when()
                .get(Routes.Reviews.GET_ALL_FOR_PRODUCT)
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
                .get(Routes.Reviews.GET_ALL_BY_CUSTOMER)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }


    @Step("Get a specific review")
    public Response getReviewById(int reviewId, Cookies sessionCookies){ // Added sessionCookies
        return given(SpecBuilder.getRequestSpec())
                .pathParam("reviewId", reviewId)
                .cookies(sessionCookies) // Added cookies
                .when()
                .get(Routes.Reviews.GET_BY_ID)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }


    @Step("Create a new review")
    public Response createReview(CreateReviewRequest reviewRequest, Cookies cookie) {
        return given(SpecBuilder.getRequestSpecWithCookie(cookie))
                .body(reviewRequest)
                .when()
                .post(Routes.Reviews.POST_NEW)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

    @Step("Update a review")
    public Response updateReview(int reviewId, CreateReviewRequest reviewRequest, Cookies cookie) {
        return given(SpecBuilder.getRequestSpecWithCookie(cookie))
                .pathParam("reviewId", reviewId)
                .body(reviewRequest)
                .when()
                .put(Routes.Reviews.UPDATE)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

    @Step("Delete a review")
    public Response deleteReview(int reviewId, Cookies cookie) {
        return given(SpecBuilder.getRequestSpecWithCookie(cookie))
                .pathParam("reviewId", reviewId)
                .when()
                .delete(Routes.Reviews.DELETE)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

}