package org.example.test_layer;

import io.qameta.allure.Description;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.POJOs.error.ErrorResponse;
import org.example.POJOs.product.GetAllProductsResponse;
import org.example.POJOs.product.Product;
import org.example.clients.ProductClient;
import org.example.data_providers.ProductDataProvider;
import org.example.util.FilterUtil;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ProductTest {

    public int getInStockProductId(){
        Response response = new ProductClient().getProducts();
        response
                .then()
                .log()
                .all()
                .statusCode(HttpStatus.SC_OK)
                .body(matchesJsonSchemaInClasspath("schemas/products-schema.json"));

        GetAllProductsResponse getAllProductsResponse = response.as(GetAllProductsResponse.class);
        List<Product> products = getAllProductsResponse.getProducts();
        for (Product product : products) {
            if (product.getStock() > 0) {
                return product.getId();
            }
        }
        throw new RuntimeException("No in-stock product found.");
    }

    // happy path
    @Story("Get All Products")
    @Description("Should be able to get all products successfully")
    @Test
    public void shouldBeAbleToGetAllProductsSuccessfully() {
        Response response = new ProductClient().getProducts();
        response.then()
                .log()
                .all()
                .statusCode(HttpStatus.SC_OK)
                .body(matchesJsonSchemaInClasspath("schemas/products-schema.json"));

        GetAllProductsResponse getAllProductsResponse = response.as(GetAllProductsResponse.class);
        List<Product> products = getAllProductsResponse.getProducts();

        assertThat("Response page number should be 1.", getAllProductsResponse.getPage(), equalTo(1));
    }

    @Story("Get All Products")
    @Description("Should be able to filter products successfully with a data provider")
    @Test(dataProvider = "productData", dataProviderClass = ProductDataProvider.class)
    public void shouldBeAbleToFilterProductsWithDataProvider(int page, int limit, String category, String supplier, double minPrice, double maxPrice, String orderBy, String order, boolean hideOutOfStock) {
        ProductClient productClient = new ProductClient();

        Map<String, Object> filters = FilterUtil.create()
                .withPage(page)
                .withLimit(limit)
                .withCategory(category)
                .withSupplier(supplier)
                .withOrderBy(orderBy, order)
                .withPriceRange(minPrice, maxPrice)
                .withHideOutOfStock(hideOutOfStock)
                .build();

        Response response = productClient.getProducts(filters);
        response.then()
                .log()
                .all()
                .statusCode(HttpStatus.SC_OK)
                .body(matchesJsonSchemaInClasspath("schemas/products-schema.json"));

        GetAllProductsResponse getAllProductsResponse = response.as(GetAllProductsResponse.class);
        List<Product> products = getAllProductsResponse.getProducts();

        if (filters.containsKey("page")) {
            assertThat("Response page number should match the requested page.", getAllProductsResponse.getPage(), equalTo(page));
        }
        if (filters.containsKey("limit")) {
            assertThat("Number of products returned should be less than or equal to the limit.", products.size(), lessThanOrEqualTo(limit));
        }

        FilterUtil.checkFilters(products, filters);
    }

    @Story("Get Product")
    @Description("Should be able to get product by ID")
    @Test(dataProvider = "existProductIds", dataProviderClass = ProductDataProvider.class)
    public void shouldBeAbleToGetProductById(int productId){
        Response response = new ProductClient().getProductById(productId);
        response.then()
                .log()
                .all()
                .statusCode(HttpStatus.SC_OK)
                .body(matchesJsonSchemaInClasspath("schemas/product-schema.json"));

        Product product = response.as(Product.class);
        assertThat("Product ID should match the requested ID.", product.getId(), equalTo(productId));
        assertThat("Product name should not be null.", product.getName(), notNullValue());
        assertThat("Product description should not be null.", product.getDescription(), notNullValue());
        assertThat("Product price should not be null.", product.getPrice(), notNullValue());
        assertThat("Product stock should not be null.", product.getStock(), notNullValue());
        assertThat("Product category name should not be null.", product.getCategoryName(), notNullValue());
        assertThat("Product supplier name should not be null.", product.getSupplierName(), notNullValue());
        assertThat("Product thumbnail should not be null.", product.getThumbnail(), notNullValue());
    }

    // sad path
    @Story("Get Product")
    @Description("Should not be able to get product with non-existent ID")
    @Test(dataProvider = "nonExistProductIds", dataProviderClass = ProductDataProvider.class)
    public void shouldNotBeAbleToGetProductWithNonExistentID(int productId) {
        Response response = new ProductClient().getProductById(productId);
        ErrorResponse errorResponse = response.as(ErrorResponse.class);
        assertThat("Status code should be 404 Not Found for a non-existent product.", response.getStatusCode(), equalTo(HttpStatus.SC_NOT_FOUND));
        assertThat("Error message should indicate that the product was not found.", errorResponse.getError().getInfo(), equalTo("Not found."));
    }
}
