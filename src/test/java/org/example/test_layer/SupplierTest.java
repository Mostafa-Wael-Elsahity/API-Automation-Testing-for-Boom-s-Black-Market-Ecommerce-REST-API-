package org.example.test_layer;

import io.qameta.allure.Description;
import io.qameta.allure.Story;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.base.BaseTest;
import org.example.clients.SuppliersClient;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.InputStream;

import static org.hamcrest.Matchers.equalTo;

public class SupplierTest extends BaseTest {

    // happy path
    @Story("Get All Suppliers")
    @Description("Should be able to get all suppliers successfully")
    @Test
    public void shouldBeAbleToGetAllSuppliersSuccessfully() {
        SuppliersClient suppliersClient = new SuppliersClient();
        InputStream schema = getClass().getClassLoader().getResourceAsStream("schemas/suppliers-schema.json");

        Response response = suppliersClient.getAllSuppliers();
        Assert.assertNotNull(schema);
        response.then().log().all()
                .statusCode(HttpStatus.SC_OK)
                .body(JsonSchemaValidator.matchesJsonSchema(schema))
                .body("suppliers[0].name", equalTo("Novina"));
    }
}