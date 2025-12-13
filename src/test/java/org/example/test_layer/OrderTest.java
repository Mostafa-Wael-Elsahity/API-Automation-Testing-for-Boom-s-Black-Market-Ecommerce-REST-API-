package org.example.test_layer;

import io.qameta.allure.*;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.POJOs.address.Address;
import org.example.POJOs.order.CreateOrderRequest;
import org.example.POJOs.order.Order;
import org.example.POJOs.order.OrderItem;
import org.example.base.BaseTest;
import org.example.clients.OrderClient;
import org.example.context.auth.AuthContext;
import org.example.data_providers.AuthDataProvider;
import org.testng.annotations.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("E-commerce")
@Story("Order")
public class OrderTest extends BaseTest {

    OrderClient orderClient = new OrderClient();

    public CreateOrderRequest createDummyOrderRequest() {
        // get in stock Product id
        int productId = new ProductTest().getInStockProductId();
        Address shippingAddress = new AddressTest().createAddress();
        Address billingAddress = new AddressTest().createAddress();
        OrderItem orderItem = new OrderItem()
                .setProductId(productId) // Assuming product with ID 1 exists
                .setPrice(10.00)
                .setQuantity(1);

        return new CreateOrderRequest()
                .setShippingAddress(shippingAddress)
                .setBillingAddress(billingAddress)
                .setStatus("completed")
                .setPaymentMethod("Card")
                .setTotal(orderItem.getPrice() * orderItem.getQuantity())
                .setItem(orderItem);
    }

    // Test for creating a new order
    @Story("Order")
    @Description("Authorized user should be able to create a new order")
    @Severity(SeverityLevel.CRITICAL)
    @Test(priority = 1, groups = {"smoke", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToCreateNewOrderSuccessfully(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        CreateOrderRequest createOrderRequest = createDummyOrderRequest();

        Response createOrderResponse = orderClient.createOrder(AuthContext.getCustomerId(), createOrderRequest, AuthContext.getSessionCookies());
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);

        assertThat(createOrderResponse.jsonPath().getInt("customerId"))
                .as("Customer ID in the created order should match the logged-in user's ID")
                .isEqualTo(AuthContext.getCustomerId());
        assertThat(createOrderResponse.jsonPath().getString("shippingAddress.addressLine1"))
                .as("Shipping address line 1 should match the request")
                .isEqualTo(createOrderRequest.getShippingAddress().getAddressLine1());
        assertThat(createOrderResponse.jsonPath().getInt("orderItems[0].product.id"))
                .as("Product ID in the created order should match the request")
                .isEqualTo(createOrderRequest.getItem().getProductId());
    }

    @Story("Order")
    @Description("Authorized user should be able to retrieve all their orders")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 2, groups = {"sanity", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToRetrieveAllOrdersSuccessfully(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        CreateOrderRequest createOrderRequest = createDummyOrderRequest();
        orderClient.createOrder(AuthContext.getCustomerId(), createOrderRequest, AuthContext.getSessionCookies())
                .then().statusCode(HttpStatus.SC_CREATED);

        Response getAllOrdersResponse = orderClient.getAllOrders(AuthContext.getCustomerId(), AuthContext.getSessionCookies());
        getAllOrdersResponse.then().statusCode(HttpStatus.SC_OK);
        List<Order> orders = getAllOrdersResponse.jsonPath().getList("orders", Order.class); // Extract as List of Order POJOs
        assertThat(orders).as("List of orders should not be empty").isNotEmpty();
        assertThat(orders.get(0).getCustomerId())
                .as("Customer ID in the retrieved order should match the logged-in user's ID")
                .isEqualTo(AuthContext.getCustomerId());
    }

    @Story("Order")
    @Description("Authorized user should be able to retrieve a single order by ID")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 3, groups = {"sanity", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToRetrieveSingleOrderSuccessfully(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        CreateOrderRequest createOrderRequest = createDummyOrderRequest();
        Response createOrderResponse = orderClient.createOrder(AuthContext.getCustomerId(), createOrderRequest, AuthContext.getSessionCookies());
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");

        Response getSingleOrderResponse = orderClient.getSingleOrder(AuthContext.getCustomerId(), orderId, AuthContext.getSessionCookies());
        getSingleOrderResponse.then().statusCode(HttpStatus.SC_OK);
        Order order = getSingleOrderResponse.as(Order.class);
        assertThat(order.getId())
                .as("Retrieved order ID should match the created order ID")
                .isEqualTo(orderId);
        assertThat(order.getCustomerId())
                .as("Customer ID in the retrieved order should match the logged-in user's ID")
                .isEqualTo(AuthContext.getCustomerId());
    }

    @Story("Order")
    @Description("Authorized user should be able to delete an order by ID")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 4, groups = {"sanity", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToDeleteOrderSuccessfully(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        CreateOrderRequest createOrderRequest = createDummyOrderRequest();
        Response createOrderResponse = orderClient.createOrder(AuthContext.getCustomerId(), createOrderRequest, AuthContext.getSessionCookies());
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");

        Response deleteOrderResponse = orderClient.deleteOrder(AuthContext.getCustomerId(), orderId, AuthContext.getSessionCookies());
        deleteOrderResponse.then().statusCode(HttpStatus.SC_OK);

        Response getSingleOrderResponse = orderClient.getSingleOrder(AuthContext.getCustomerId(), orderId, AuthContext.getSessionCookies());
        getSingleOrderResponse.then().statusCode(HttpStatus.SC_NOT_FOUND);
    }

    @Story("Order")
    @Description("Unauthorized user should not be able to create an order")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 5, groups = {"regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToCreateOrderAsUnauthorizedUser(String username, String password) {
        new AuthTests().successfullyLogin(username, password);
        Cookies unauthorizedCookies = new Cookies(); // Empty cookies for unauthorized access

        CreateOrderRequest createOrderRequest = createDummyOrderRequest();

        Response createOrderResponse = orderClient.createOrder(AuthContext.getCustomerId(), createOrderRequest, unauthorizedCookies);
        createOrderResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);
        assertThat(createOrderResponse.jsonPath().getString("error.info"))
                .as("Error message for unauthorized order creation should be correct")
                .isEqualTo("Unauthorized");
    }

    @Story("Order")
    @Description("Unauthorized user should not be able to retrieve all orders")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 6, groups = {"regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToRetrieveAllOrdersAsUnauthorizedUser(String username, String password) {
        new AuthTests().successfullyLogin(username, password);
        Cookies unauthorizedCookies = new Cookies();

        Response getAllOrdersResponse = orderClient.getAllOrders(AuthContext.getCustomerId(), unauthorizedCookies);
        getAllOrdersResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);
        assertThat(getAllOrdersResponse.jsonPath().getString("error.info"))
                .as("Error message for unauthorized order retrieval should be correct")
                .isEqualTo("Unauthorized");
    }

    @Story("Order")
    @Description("Unauthorized user should not be able to retrieve a single order")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 7, groups = {"regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToRetrieveSingleOrderAsUnauthorizedUser(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        CreateOrderRequest createOrderRequest = createDummyOrderRequest();
        Response createOrderResponse = orderClient.createOrder(AuthContext.getCustomerId(), createOrderRequest, AuthContext.getSessionCookies());
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");
        Cookies unauthorizedCookies = new Cookies();

        Response getSingleOrderResponse = orderClient.getSingleOrder(AuthContext.getCustomerId(), orderId, unauthorizedCookies);
        getSingleOrderResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);
        assertThat(getSingleOrderResponse.jsonPath().getString("error.info"))
                .as("Error message for unauthorized order retrieval should be correct")
                .isEqualTo("Unauthorized");
    }

    @Story("Order")
    @Description("Unauthorized user should not be able to delete an order")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 8, groups = {"regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToDeleteOrderAsUnauthorizedUser(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        CreateOrderRequest createOrderRequest = createDummyOrderRequest();
        Response createOrderResponse = orderClient.createOrder(AuthContext.getCustomerId(), createOrderRequest, AuthContext.getSessionCookies());
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");

        Cookies unauthorizedCookies = new Cookies();

        Response deleteOrderResponse = orderClient.deleteOrder(AuthContext.getCustomerId(), orderId, unauthorizedCookies);
        deleteOrderResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);
        assertThat(deleteOrderResponse.jsonPath().getString("error.info"))
                .as("Error message for unauthorized order deletion should be correct")
                .isEqualTo("Unauthorized");
    }

    @Story("Order")
    @Description("Should not be able to retrieve a non-existent order")
    @Severity(SeverityLevel.MINOR)
    @Test(priority = 9, groups = {"regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToRetrieveNonExistentOrder(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        int nonExistentOrderId = 99999; // Assuming this ID does not exist

        Response getSingleOrderResponse = orderClient.getSingleOrder(AuthContext.getCustomerId(), nonExistentOrderId, AuthContext.getSessionCookies());
        getSingleOrderResponse.then().statusCode(HttpStatus.SC_NOT_FOUND);
        assertThat(getSingleOrderResponse.jsonPath().getString("error.info"))
                .as("Error message for non-existent order should be correct")
                .isEqualTo("Order with id " + nonExistentOrderId + " does not exist.");
    }

    @Story("Order")
    @Description("Should not be able to delete a non-existent order")
    @Severity(SeverityLevel.MINOR)
    @Test(priority = 10, groups = {"regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToDeleteNonExistentOrder(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        int nonExistentOrderId = 99999;

        Response deleteOrderResponse = orderClient.deleteOrder(AuthContext.getCustomerId(), nonExistentOrderId, AuthContext.getSessionCookies());
        deleteOrderResponse.then().statusCode(HttpStatus.SC_NOT_FOUND);
        assertThat(deleteOrderResponse.jsonPath().getString("error.info"))
                .as("Error message for non-existent order deletion should be correct")
                .isEqualTo("Not found.");
    }

}
