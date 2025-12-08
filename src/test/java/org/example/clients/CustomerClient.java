package org.example.clients;

import io.qameta.allure.Story;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import org.example.POJOs.customer.Customer;
import org.example.core.Routes;
import org.example.core.SpecBuilder;

import static io.restassured.RestAssured.given;

public class CustomerClient {
    @Story("Get a customer data")
    public Response getCustomer(int customerId, Cookies sessionCookies) {
        return given(SpecBuilder.getRequestSpec())
                .pathParam("customerId", customerId)
                .cookies(sessionCookies)
                .when()
                .get(Routes.Customers.GET_BY_ID)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

    @Story("Update a customer details")
    public Response updateCustomerDetails(int customerId, Customer customer, Cookies sessionCookies){
        return given(SpecBuilder.getRequestSpec())
                .pathParam("customerId", customerId)
                .cookies(sessionCookies)
                .body(customer)
                .when()
                .put(Routes.Customers.UPDATE_DETAILS)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

    @Story("Delete a customer")
    public Response deleteCustomer(int customerId, Cookies sessionCookies){
        return given(SpecBuilder.getRequestSpec())
                .pathParam("customerId", customerId)
                .cookies(sessionCookies)
                .when()
                .delete(Routes.Customers.DELETE)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

    @Story("Get a customer favorites")
    public Response getCustomerFavorites(int customerId, Cookies sessionCookies){
        return given(SpecBuilder.getRequestSpec())
                .pathParam("customerId", customerId)
                .cookies(sessionCookies)
                .when()
                .get(Routes.Customers.GET_FAVORITES)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

}
