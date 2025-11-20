package org.example.clients;

import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.example.core.Routes;
import org.example.core.SpecBuilder;

import static io.restassured.RestAssured.given;

public class CustomerClient {
    @Story("Get a customer data")
    public Response getCustomer(int customerId) {
        return given(SpecBuilder.getRequestSpec())
                .pathParam("customerId", customerId)
                .when()
                .get(Routes.GET_CUSTOMER_BY_ID)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

    @Story("Update a customer details")
    public Response updateCustomerDetails(int customerId){
        return given(SpecBuilder.getRequestSpec())
                .pathParam("customerId", customerId)
                .when()
                .put(Routes.UPDATE_CUSTOMER_DETAILS)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

    @Story("Delete a customer")
    public Response deleteCustomer(int customerId){
        return given(SpecBuilder.getRequestSpec())
                .pathParam("customerId", customerId)
                .when()
                .delete(Routes.DELETE_CUSTOMER)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

    @Story("Get a customer favorites")
    public Response getCustomerFavorites(int customerId){
        return given(SpecBuilder.getRequestSpec())
                .pathParam("customerId", customerId)
                .when()
                .get(Routes.GET_CUSTOMER_Favorites)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

}
