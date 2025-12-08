package org.example.clients;


import io.qameta.allure.Story;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import org.example.POJOs.cart.CartItem;
import org.example.core.Routes;
import org.example.core.SpecBuilder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static io.restassured.RestAssured.given;

public class CartClient {

    @Story("Get customer cart items")
    public Response getCustomerCartItems(int customerId, Cookies sessionCookies) {
        return given(SpecBuilder.getRequestSpec())
                .pathParam("customerId", customerId)
                .cookies(sessionCookies)
                .when()
                .get(Routes.Cart.GET_ITEMS)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

    @Story("Replace customer cart contents")
    public Response replaceCartContents(int customerId, List<CartItem> newCartItems, Cookies sessionCookies) {
        return given(SpecBuilder.getRequestSpec())
                .pathParam("customerId", customerId)
                .cookies(sessionCookies)
                .body(newCartItems)
                .when()
                .put(Routes.Cart.UPDATE_ITEMS)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

    @Story("Get cart, add/update product, and update cart for customer ID {customerId}")
    public Response addItemAndUpdateCart(int customerId, CartItem itemToAdd, Cookies sessionCookies) {
        Response getResponse = getCustomerCartItems(customerId, sessionCookies);
        CartItem[] cartItems = getResponse.as(CartItem[].class);
        List<CartItem> modifiedCartList = new ArrayList<>(Arrays.asList(cartItems));

        Optional<CartItem> existingItem = modifiedCartList.stream()
                .filter(ci -> ci.getProduct().getId() == itemToAdd.getProduct().getId())
                .findFirst();

        if (existingItem.isPresent()) {
            existingItem.get().setQuantity(existingItem.get().getQuantity() + itemToAdd.getQuantity());
        } else {
            modifiedCartList.add(itemToAdd);
        }

        return replaceCartContents(customerId, modifiedCartList, sessionCookies);
    }

    @Story("Get cart, remove product ID {productIdToRemove}, and update cart for customer ID {customerId}")
    public Response removeItemAndUpdateCart(int customerId, int productIdToRemove, Cookies sessionCookies) {
        Response getResponse = getCustomerCartItems(customerId, sessionCookies);
        CartItem[] cartItems = getResponse.as(CartItem[].class);
        List<CartItem> modifiedCartList = new ArrayList<>(Arrays.asList(cartItems));

        modifiedCartList.removeIf(cartItem -> cartItem.getProduct().getId() == productIdToRemove);

        return replaceCartContents(customerId, modifiedCartList, sessionCookies);
    }
}