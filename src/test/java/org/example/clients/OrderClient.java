package org.example.clients;

import io.qameta.allure.Story;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import org.example.POJOs.order.CreateOrderRequest;
import org.example.POJOs.order.Order; // Import the Order POJO
import org.example.core.Routes;
import org.example.core.SpecBuilder;

import java.util.List; // Import List

import static io.restassured.RestAssured.given;


public class OrderClient {


    @Story("Get Customer Orders")
    public Response getAllOrders(int customerId, Cookies sessionCookies) { // Changed return type to List<Order>
        return given(SpecBuilder.getRequestSpec())
                .pathParam("customerId", customerId)
                .cookies(sessionCookies)
                .when()
                .get(Routes.Orders.GET_ALL)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }


    @Story("Create a new order")
    public Response createOrder(int customerId, CreateOrderRequest createOrderRequest, Cookies sessionCookies) {
        return given(SpecBuilder.getRequestSpec())
                .pathParam("customerId", customerId)
                .cookies(sessionCookies)
                .body(createOrderRequest)
                .when()
                .post(Routes.Orders.CREATE_NEW)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

    @Story("Get a single order")
    public Response getSingleOrder(int customerId, int orderId, Cookies sessionCookies) { // Changed return type to Order
        return given(SpecBuilder.getRequestSpec())
                .pathParam("customerId", customerId)
                .pathParam("orderId", orderId)
                .cookies(sessionCookies)
                .when()
                .get(Routes.Orders.GET_SINGLE)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response(); // Extract as Order POJO
    }

    @Story("Delete an order")
    public Response deleteOrder(int customerId, int orderId, Cookies sessionCookies) {
        return given(SpecBuilder.getRequestSpec())
                .pathParam("customerId", customerId)
                .pathParam("orderId", orderId)
                .cookies(sessionCookies)
                .when()
                .delete(Routes.Orders.DELETE)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

}