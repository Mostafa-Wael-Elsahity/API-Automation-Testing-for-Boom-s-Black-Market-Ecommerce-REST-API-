package org.example.test_layer;

import io.qameta.allure.*;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.base.BaseTest;
import org.example.clients.SuppliersClient;
import org.testng.annotations.Test;

import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("E-commerce")
@Feature("Supplier")
public class SupplierTest extends BaseTest {

    // happy path
    @Story("Get All Suppliers")
    @Description("Should be able to get all suppliers successfully")
    @Severity(SeverityLevel.CRITICAL)
    @Test(priority = 1, groups = {"smoke", "regression"})
    public void shouldBeAbleToGetAllSuppliersSuccessfully() {
        SuppliersClient suppliersClient = new SuppliersClient();
        InputStream schema = getClass().getClassLoader().getResourceAsStream("schemas/suppliers-schema.json");
        assertThat(schema).as("Suppliers JSON schema should not be null").isNotNull();

        Response response = suppliersClient.getAllSuppliers();
        response.then()
                .statusCode(HttpStatus.SC_OK)
                .body(JsonSchemaValidator.matchesJsonSchema(schema));

        assertThat(response.jsonPath().getString("suppliers[0].name"))
                .as("First supplier name should be 'Novina'")
                .isEqualTo("Novina");
    }
}
