package org.example.clients;

import io.qameta.allure.Story;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import org.example.POJOs.wishlist.UpdateWishlistRequest;
import org.example.core.Routes;
import org.example.core.SpecBuilder;


import java.util.List;

import static io.restassured.RestAssured.given;


public class WishlistClient {

    @Story("Get customer wishlist items")
    public Response getCustomerWishlistItems(int customerId, Cookies sessionCookies) {
        return given(SpecBuilder.getRequestSpec())
                .pathParam("customerId", customerId)
                .cookies(sessionCookies)
                .when()
                .get(Routes.Wishlist.GET_ITEMS)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }


    @Story("Update customer wishlist items")
    public Response updateCustomerWishlistItems(int customerId, List<UpdateWishlistRequest> wishlistRequest, Cookies sessionCookies) {
        return given(SpecBuilder.getRequestSpec())
                .pathParam("customerId", customerId)
                .cookies(sessionCookies)
                .body(wishlistRequest)
                .when()
                .put(Routes.Wishlist.UPDATE_ITEMS)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }





}
