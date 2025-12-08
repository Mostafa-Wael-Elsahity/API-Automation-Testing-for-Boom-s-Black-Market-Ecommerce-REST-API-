package org.example.clients;

import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.core.Routes;
import org.example.core.SpecBuilder;

import static io.restassured.RestAssured.given;


public class CategoriesClient {


    @Story("Get all categories")
    public Response getAllCategories() {
        return given(SpecBuilder.getRequestSpec())
                .when()
                .get(Routes.Categories.GET_ALL)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }
}