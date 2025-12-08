package org.example.clients;

import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.example.core.Routes;
import org.example.core.SpecBuilder;


import static io.restassured.RestAssured.given;


public class SuppliersClient {


    @Story("Get all suppliers")
    public Response getAllSuppliers() {
        return given(SpecBuilder.getRequestSpec())
                .when()
                .get(Routes.Suppliers.GET_ALL)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }


}
