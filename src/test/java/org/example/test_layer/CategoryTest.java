package org.example.test_layer;

import io.qameta.allure.*;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.base.BaseTest;
import org.example.clients.CategoriesClient;
import org.testng.annotations.Test;

import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("E-commerce")
@Feature("Category")
public class CategoryTest extends BaseTest {

    @Story("Get All Categories")
    @Description("Should be able to get all categories successfully")
    @Severity(SeverityLevel.CRITICAL)
    @Test(priority = 1, groups = {"smoke", "regression"})
    public void shouldBeAbleToGetAllCategoriesSuccessfully() {
        CategoriesClient categoriesClient = new CategoriesClient();
        InputStream schema = getClass().getClassLoader().getResourceAsStream("schemas/categories-schema.json");
        assertThat(schema).as("Categories JSON schema should not be null").isNotNull();

        Response response = categoriesClient.getAllCategories();
        response.then()
                .statusCode(HttpStatus.SC_OK)
                .body(JsonSchemaValidator.matchesJsonSchema(schema));

        assertThat(response.jsonPath().getString("categories[0].name"))
                .as("First category name should be 'Consumables'")
                .isEqualTo("Consumables");
    }
}
