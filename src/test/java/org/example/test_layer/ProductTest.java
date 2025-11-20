package org.example.test_layer;

import io.qameta.allure.Description;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.POJOs.error.ErrorResponse;
import org.example.POJOs.product.GetAllProductsResponse;
import org.example.POJOs.product.Product;
import org.example.clients.ProductClient;
import org.example.core.Routes;
import org.example.core.SpecBuilder;
import org.example.data_providers.ProductDataProvider;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.example.core.SpecBuilder.getRequestSpec;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

public class ProductTest {

    @Story("Get All Products")
    @Description("Should be able to get all products successfully")
    @Test
    public void shouldBeAbleToGetAllProductsSuccessfully() {
        Response response = new ProductClient().getProducts();
        GetAllProductsResponse getAllProductsResponse = response.as(GetAllProductsResponse.class);
        System.out.println(getAllProductsResponse);
    }

    @Story("Get All Products")
    @Description("Should be able to filter products successfully")
    @Test(dataProvider = "productData", dataProviderClass = ProductDataProvider.class)
    public void shouldBeAbleToFilterProducts(int page, int limit, String category) {
        ProductClient productClient = new ProductClient();
        Map<String, Object> filters = new HashMap<>();
        filters.put("page", page);
        filters.put("limit", limit);
        filters.put("category", "consumable");
        filters.put("supplier", "Novina");
        filters.put("orderBy", "id");
        filters.put("order", "desc");
        filters.put("hideOutOfStock", true);
        filters.put("minPrice", 0.01);
        filters.put("maxPrice", 10000);
        Response response = productClient.getProducts(filters);
        response.then().statusCode(200);
    }

    @Story("Get Product")
    @Description("Should be able to get product successfully")
    @Test(dataProvider = "existIds", dataProviderClass = ProductDataProvider.class)
    public void shouldBeAbleToGetProductSuccessfully(int productId) {
        Response response = new ProductClient().getProductById(productId);
        Product product = response.as(Product.class);
        System.out.println(product);
        assertThat(product.getId(), equalTo(productId));
    }

    @Story("Get Product")
    @Description("Should not be able to get product with non-existent ID")
    @Test(dataProvider = "nonExistIds", dataProviderClass = ProductDataProvider.class)
    public void shouldNotBeAbleToGetProductWithNonExistentID(int productId) {
        Response response = new ProductClient().getProductById(productId);
        ErrorResponse errorResponse = response.as(ErrorResponse.class);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.SC_NOT_FOUND));
        assertThat(errorResponse.getError().getInfo(), equalTo("Not found."));
    }

}
