package org.example.test_layer;

import io.qameta.allure.Description;
import io.qameta.allure.Story;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.base.BaseTest;
import org.example.clients.CategoriesClient;
import org.testng.annotations.Test;

import java.io.InputStream;

import static org.hamcrest.Matchers.equalTo;

public class CategoryTest extends BaseTest {

    @Story("Get All Categories")
    @Description("Should be able to get all categories successfully")
    @Test
    public void shouldBeAbleToGetAllCategoriesSuccessfully() {
        CategoriesClient categoriesClient = new CategoriesClient();
        InputStream schema = getClass().getClassLoader().getResourceAsStream("schemas/categories-schema.json");

        Response response = categoriesClient.getAllCategories();
        response.then().log().all()
                .statusCode(HttpStatus.SC_OK)
                .body(JsonSchemaValidator.matchesJsonSchema(schema))
                .body("categories[0].name", equalTo("Consumables"));
    }
}