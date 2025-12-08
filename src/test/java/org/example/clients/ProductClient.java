package org.example.clients;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.example.core.Routes;
import org.example.core.SpecBuilder;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class ProductClient {

    @Step("Get all products for specific product")
    public Response getProducts() {
        return given(SpecBuilder.getRequestSpec())
                .when()
                .get(Routes.Products.GET_ALL)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

    @Step("Get all products with filters")
    public Response getProducts(Map<String, Object> queryParams) {
        return given(SpecBuilder.getRequestSpec())
                .queryParams(queryParams)
                .when()
                .get(Routes.Products.GET_ALL)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

    @Step("Get product by ID")
    public Response getProductById(int productId){
        return given(SpecBuilder.getRequestSpec())
                .pathParam("productId", productId)
                .when()
                .get(Routes.Products.GET_BY_ID)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

}