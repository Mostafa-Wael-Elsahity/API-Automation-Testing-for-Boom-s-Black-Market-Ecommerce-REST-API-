package org.example.test_layer;

import com.github.javafaker.Faker;
import io.qameta.allure.Description;
import io.qameta.allure.Story;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.POJOs.address.Address;
import org.example.POJOs.login.LoginUserRequest;
import org.example.POJOs.order.CreateOrderRequest;
import org.example.POJOs.order.Order;
import org.example.POJOs.order.OrderItem;
import org.example.clients.OrderClient;
import org.example.base.BaseTest;
import org.example.data_providers.AuthDataProvider;
import org.testng.annotations.Test;


import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OrderTest extends BaseTest {

    OrderClient orderClient = new OrderClient();
    Faker faker = new Faker();

    public Response getLoggedInCustomer(String username, String password) {
        LoginUserRequest loginUserRequest = new LoginUserRequest()
                .setUsername(username)
                .setPassword(password);
        Response loginUserResponse = authUser.loginUser(loginUserRequest);
        loginUserResponse.then().statusCode(HttpStatus.SC_OK);
        return loginUserResponse;
    }

    public CreateOrderRequest createDummyOrderRequest(int customerId) {
        Address shippingAddress = new Address()
                .setAddressLine1(faker.address().streetAddress())
                .setAddressLine2(faker.address().secondaryAddress())
                .setCity(faker.address().city())
                .setCounty(faker.address().state())
                .setPostCode(faker.address().zipCode());

        Address billingAddress = new Address()
                .setAddressLine1(faker.address().streetAddress())
                .setAddressLine2(faker.address().secondaryAddress())
                .setCity(faker.address().city())
                .setCounty(faker.address().state())
                .setPostCode(faker.address().zipCode());

        OrderItem orderItem = new OrderItem()
                .setProductId(1) // Assuming product with ID 1 exists
                .setPrice(10.00)
                .setQuantity(2);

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
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToCreateNewOrderSuccessfully(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        CreateOrderRequest createOrderRequest = createDummyOrderRequest(customerId);

        Response createOrderResponse = orderClient.createOrder(customerId, createOrderRequest, sessionCookies);
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        createOrderResponse.then().body("customerId", equalTo(customerId)); // Corrected JSON path
        createOrderResponse.then().body("shippingAddress.addressLine1", equalTo(createOrderRequest.getShippingAddress().getAddressLine1())); // Corrected JSON path
        createOrderResponse.then().body("orderItems[0].product.id", equalTo(createOrderRequest.getItem().getProductId())); // Corrected JSON path
    }

    @Story("Order")
    @Description("Authorized user should be able to retrieve all their orders")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToRetrieveAllOrdersSuccessfully(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        CreateOrderRequest createOrderRequest = createDummyOrderRequest(customerId);
        orderClient.createOrder(customerId, createOrderRequest, sessionCookies)
                .then().statusCode(HttpStatus.SC_CREATED);

        Response getAllOrdersResponse = orderClient.getAllOrders(customerId, sessionCookies);
        getAllOrdersResponse.then().statusCode(HttpStatus.SC_OK);
        List<Order> orders = getAllOrdersResponse.jsonPath().getList("orders", Order.class); // Extract as List of Order POJOs
        assertThat(orders, not(empty()));
        assertThat(orders.get(0).getCustomerId(), equalTo(customerId));
    }

    @Story("Order")
    @Description("Authorized user should be able to retrieve a single order by ID")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToRetrieveSingleOrderSuccessfully(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        CreateOrderRequest createOrderRequest = createDummyOrderRequest(customerId);
        Response createOrderResponse = orderClient.createOrder(customerId, createOrderRequest, sessionCookies);
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");

        Response getSingleOrderResponse = orderClient.getSingleOrder(customerId, orderId, sessionCookies);
        getSingleOrderResponse.then().statusCode(HttpStatus.SC_OK);
        Order order = getSingleOrderResponse.as(Order.class);
        assertThat(order.getId(), equalTo(orderId));
        assertThat(order.getCustomerId(), equalTo(customerId));
    }

    @Story("Order")
    @Description("Authorized user should be able to delete an order by ID")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToDeleteOrderSuccessfully(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        CreateOrderRequest createOrderRequest = createDummyOrderRequest(customerId);
        Response createOrderResponse = orderClient.createOrder(customerId, createOrderRequest, sessionCookies);
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");

        Response deleteOrderResponse = orderClient.deleteOrder(customerId, orderId, sessionCookies);
        deleteOrderResponse.then().statusCode(HttpStatus.SC_OK);

        Response getSingleOrderResponse = orderClient.getSingleOrder(customerId, orderId, sessionCookies);
        getSingleOrderResponse.then().statusCode(HttpStatus.SC_NOT_FOUND);
    }

    @Story("Order")
    @Description("Unauthorized user should not be able to create an order")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToCreateOrderAsUnauthorizedUser(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies unauthorizedCookies = new Cookies(); // Empty cookies for unauthorized access

        CreateOrderRequest createOrderRequest = createDummyOrderRequest(customerId);

        Response createOrderResponse = orderClient.createOrder(customerId, createOrderRequest, unauthorizedCookies);
        createOrderResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);
        createOrderResponse.then().body("error.info", equalTo("Unauthorized"));
    }

    @Story("Order")
    @Description("Unauthorized user should not be able to retrieve all orders")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToRetrieveAllOrdersAsUnauthorizedUser(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies unauthorizedCookies = new Cookies();

        Response getAllOrdersResponse = orderClient.getAllOrders(customerId, unauthorizedCookies);
        getAllOrdersResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);
        getAllOrdersResponse.then().body("error.info", equalTo("Unauthorized"));
    }

    @Story("Order")
    @Description("Unauthorized user should not be able to retrieve a single order")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToRetrieveSingleOrderAsUnauthorizedUser(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        CreateOrderRequest createOrderRequest = createDummyOrderRequest(customerId);
        Response createOrderResponse = orderClient.createOrder(customerId, createOrderRequest, sessionCookies);
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");
        Cookies unauthorizedCookies = new Cookies();

        Response getSingleOrderResponse = orderClient.getSingleOrder(customerId, orderId, unauthorizedCookies);
        getSingleOrderResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);
        getSingleOrderResponse.then().body("error.info", equalTo("Unauthorized"));
    }

    @Story("Order")
    @Description("Unauthorized user should not be able to delete an order")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToDeleteOrderAsUnauthorizedUser(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        CreateOrderRequest createOrderRequest = createDummyOrderRequest(customerId);
        Response createOrderResponse = orderClient.createOrder(customerId, createOrderRequest, sessionCookies);
        createOrderResponse.then().statusCode(HttpStatus.SC_CREATED);
        int orderId = createOrderResponse.jsonPath().getInt("id");

        Cookies unauthorizedCookies = new Cookies();

        Response deleteOrderResponse = orderClient.deleteOrder(customerId, orderId, unauthorizedCookies);
        deleteOrderResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);
        deleteOrderResponse.then().body("error.info", equalTo("Unauthorized"));
    }

    @Story("Order")
    @Description("Should not be able to retrieve a non-existent order")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToRetrieveNonExistentOrder(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        int nonExistentOrderId = 99999; // Assuming this ID does not exist

        Response getSingleOrderResponse = orderClient.getSingleOrder(customerId, nonExistentOrderId, sessionCookies);
        getSingleOrderResponse.then().statusCode(HttpStatus.SC_NOT_FOUND);
        getSingleOrderResponse.then().body("error.info", equalTo("Order with id " + nonExistentOrderId + " does not exist."));
    }

    @Story("Order")
    @Description("Should not be able to delete a non-existent order")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToDeleteNonExistentOrder(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        int nonExistentOrderId = 99999;

        Response deleteOrderResponse = orderClient.deleteOrder(customerId, nonExistentOrderId, sessionCookies);
        deleteOrderResponse.then().statusCode(HttpStatus.SC_NOT_FOUND);
        deleteOrderResponse.then().body("error.info", equalTo("Not found."));
    }

}