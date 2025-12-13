package org.example.test_layer;

import io.qameta.allure.*;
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
import static org.assertj.core.api.Assertions.assertThat;

@Epic("E-commerce")
@Feature("Product")
public class ProductTest {

    public int getInStockProductId() {
        Response response = new ProductClient().getProducts();
        response
                .then()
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
    @Severity(SeverityLevel.CRITICAL)
    @Test(priority = 1, groups = {"smoke", "regression"})
    public void shouldBeAbleToGetAllProductsSuccessfully() {
        Response response = new ProductClient().getProducts();
        response.then()
                .statusCode(HttpStatus.SC_OK)
                .body(matchesJsonSchemaInClasspath("schemas/products-schema.json"));

        GetAllProductsResponse getAllProductsResponse = response.as(GetAllProductsResponse.class);

        assertThat(getAllProductsResponse.getPage())
                .as("Response page number should be 1.")
                .isEqualTo(1);
    }

    @Story("Get All Products")
    @Description("Should be able to filter products successfully with a data provider")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 2, groups = {"sanity", "regression"}, dataProvider = "productData", dataProviderClass = ProductDataProvider.class)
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
                .statusCode(HttpStatus.SC_OK)
                .body(matchesJsonSchemaInClasspath("schemas/products-schema.json"));

        GetAllProductsResponse getAllProductsResponse = response.as(GetAllProductsResponse.class);
        List<Product> products = getAllProductsResponse.getProducts();

        if (filters.containsKey("page")) {
            assertThat(getAllProductsResponse.getPage())
                    .as("Response page number should match the requested page.")
                    .isEqualTo(page);
        }
        if (filters.containsKey("limit")) {
            assertThat(products.size())
                    .as("Number of products returned should be less than or equal to the limit.")
                    .isLessThanOrEqualTo(limit);
        }

        FilterUtil.checkFilters(products, filters);
    }

    @Story("Get Product")
    @Description("Should be able to get product by ID")
    @Severity(SeverityLevel.CRITICAL)
    @Test(priority = 3, groups = {"smoke", "regression"}, dataProvider = "existProductIds", dataProviderClass = ProductDataProvider.class)
    public void shouldBeAbleToGetProductById(int productId) {
        Response response = new ProductClient().getProductById(productId);
        response.then()
                .statusCode(HttpStatus.SC_OK)
                .body(matchesJsonSchemaInClasspath("schemas/product-schema.json"));

        Product product = response.as(Product.class);
        assertThat(product.getId())
                .as("Product ID should match the requested ID.")
                .isEqualTo(productId);
        assertThat(product.getName()).as("Product name should not be null.").isNotNull();
        assertThat(product.getDescription()).as("Product description should not be null.").isNotNull();
        assertThat(product.getPrice()).as("Product price should not be null.").isNotNull();
        assertThat(product.getStock()).as("Product stock should not be null.").isNotNull();
        assertThat(product.getCategoryName()).as("Product category name should not be null.").isNotNull();
        assertThat(product.getSupplierName()).as("Product supplier name should not be null.").isNotNull();
        assertThat(product.getThumbnail()).as("Product thumbnail should not be null.").isNotNull();
    }

    // sad path
    @Story("Get Product")
    @Description("Should not be able to get product with non-existent ID")
    @Severity(SeverityLevel.MINOR)
    @Test(priority = 4, groups = {"regression"}, dataProvider = "nonExistProductIds", dataProviderClass = ProductDataProvider.class)
    public void shouldNotBeAbleToGetProductWithNonExistentID(int productId) {
        Response response = new ProductClient().getProductById(productId);
        response.then()
                .statusCode(HttpStatus.SC_NOT_FOUND);

        ErrorResponse errorResponse = response.as(ErrorResponse.class);
        assertThat(errorResponse.getError().getInfo())
                .as("Error message should indicate that the product was not found.")
                .isEqualTo("Not found.");
    }
}
