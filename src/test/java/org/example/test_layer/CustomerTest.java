package org.example.test_layer;

import io.qameta.allure.*;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.POJOs.customer.Customer;
import org.example.base.BaseTest;
import org.example.clients.CustomerClient;
import org.example.context.auth.AuthContext;
import org.example.data_providers.AuthDataProvider;
import org.example.data_providers.CustomerDataProvider;
import org.testng.annotations.Test;

import java.io.InputStream;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchema;
import static org.assertj.core.api.Assertions.assertThat;

@Epic("E-commerce")
@Feature("Customer")
public class CustomerTest extends BaseTest {

    // happy path
    @Story("Customer's Data")
    @Description("authorized to get customer's data successfully")
    @Severity(SeverityLevel.CRITICAL)
    @Test(priority = 1, groups = {"smoke", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void authorizedToGetCustomerData(String username, String password){
        // step 1 : login successfully
        new AuthTests().successfullyLogin(username,password);

        CustomerClient customerClient = new CustomerClient();
        // step 2 : get customer data
        Response response = customerClient.getCustomer(AuthContext.getCustomerId(), AuthContext.getSessionCookies());
        InputStream schema = getClass().getClassLoader().getResourceAsStream("schemas/customer-schema.json");
        assertThat(schema).as("Customer JSON schema should not be null").isNotNull();

        response.then()
                .statusCode(HttpStatus.SC_OK)
                .body(matchesJsonSchema(schema));
        Customer customer = response.as(Customer.class);
        assertThat(customer.getId())
                .as("Customer ID should match the logged-in user's ID")
                .isEqualTo((long)AuthContext.getCustomerId());
    }

    @Story("Update Customer's data")
    @Description("authorized to update customer details successfully by customer ID")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 2, groups = {"sanity", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void updateCustomerDetails(String username, String password){
        // step 1 : login successfully
        new AuthTests().successfullyLogin(username,password);

        Customer customer = new Customer();
        customer.setName(faker.name().fullName());
        customer.setUsername(faker.name().username());
        customer.setEmail(faker.internet().emailAddress());
        customer.setPhone(faker.phoneNumber().phoneNumber());
        customer.setPassword(password);

        CustomerClient customerClient = new CustomerClient();
        Response response = customerClient.updateCustomerDetails(AuthContext.getCustomerId(), customer, AuthContext.getSessionCookies());
        InputStream schema = getClass().getClassLoader().getResourceAsStream("schemas/customer-schema.json");
        assertThat(schema).as("Customer JSON schema should not be null").isNotNull();
        response.then()
                .statusCode(HttpStatus.SC_OK)
                .body(matchesJsonSchema(schema));

        Customer updatedCustomer = response.as(Customer.class);
        assertThat(updatedCustomer.getId())
                .as("Updated customer ID should match the original ID")
                .isEqualTo((long)AuthContext.getCustomerId());
        assertThat(updatedCustomer.getName())
                .as("Updated customer name should match the provided name")
                .isEqualTo(customer.getName());
        assertThat(updatedCustomer.getUsername())
                .as("Updated customer username should match the provided username")
                .isEqualTo(customer.getUsername());
        assertThat(updatedCustomer.getEmail())
                .as("Updated customer email should match the provided email")
                .isEqualTo(customer.getEmail());
        assertThat(updatedCustomer.getPhone())
                .as("Updated customer phone should match the provided phone")
                .isEqualTo(customer.getPhone());
    }

    @Story("Delete Customer")
    @Description("authorized to delete customer successfully by customer ID")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 3, groups = {"sanity", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void deleteCustomer(String username, String password){
        // step 1 : login successfully
        new AuthTests().successfullyLogin(username,password);

        CustomerClient customerClient = new CustomerClient();
        Response response = customerClient.deleteCustomer(AuthContext.getCustomerId(), AuthContext.getSessionCookies());
        response.then()
                .statusCode(HttpStatus.SC_OK);
    }

    @Story("Get Customer's favorites")
    @Description("Get customer's favorites successfully by customer ID")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 4, groups = {"sanity", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void getCustomerFavorites(String username, String password){
        // step 1 : login successfully
        new AuthTests().successfullyLogin(username,password);

        CustomerClient customerClient = new CustomerClient();
        Response response = customerClient.getCustomerFavorites(AuthContext.getCustomerId(), AuthContext.getSessionCookies());
        response.then()
                .statusCode(HttpStatus.SC_OK);
    }

    // sad path
    @Story("Customer's Data")
    @Description("Unable to get customer data by non-existent customer ID")
    @Severity(SeverityLevel.MINOR)
    @Test(priority = 5, groups = {"regression"}, dataProvider = "nonExistCustomerIds", dataProviderClass = CustomerDataProvider.class)
    public void getNonExistentCustomerData(int customerId){
        CustomerClient customerClient = new CustomerClient();
        Cookies sessionCookies = new Cookies();
        Response response = customerClient.getCustomer(customerId, sessionCookies);
        response.then()
                .statusCode(HttpStatus.SC_NOT_FOUND);
    }

    @Story("Update Customer's data")
    @Description("Unable to update customer details by non-existent customer ID")
    @Severity(SeverityLevel.MINOR)
    @Test(priority = 6, groups = {"regression"}, dataProvider = "nonExistCustomerIds", dataProviderClass = CustomerDataProvider.class)
    public void updateNonExistentCustomerDetails(int customerId){
        Customer customer = new Customer();
        CustomerClient customerClient = new CustomerClient();
        Cookies sessionCookies = new Cookies();
        Response response = customerClient.updateCustomerDetails(customerId, customer, sessionCookies);
        response.then()
                .statusCode(HttpStatus.SC_NOT_FOUND);
    }

    @Story("Delete Customer")
    @Description("Unable to delete customer by non-existent customer ID")
    @Severity(SeverityLevel.MINOR)
    @Test(priority = 7, groups = {"regression"}, dataProvider = "nonExistCustomerIds", dataProviderClass = CustomerDataProvider.class)
    public void deleteNonExistentCustomer(int customerId){
        CustomerClient customerClient = new CustomerClient();
        Cookies sessionCookies = new Cookies();
        Response response = customerClient.deleteCustomer(customerId, sessionCookies);
        response.then()
                .statusCode(HttpStatus.SC_NOT_FOUND);
    }

    @Story("Get Customer's favorites")
    @Description("Unable to get customer's favorites by non-existent customer ID")
    @Severity(SeverityLevel.MINOR)
    @Test(priority = 8, groups = {"regression"}, dataProvider = "nonExistCustomerIds", dataProviderClass = CustomerDataProvider.class)
    public void getNonExistentCustomerFavorites(int customerId){
        CustomerClient customerClient = new CustomerClient();
        Cookies sessionCookies = new Cookies();
        Response response = customerClient.getCustomerFavorites(customerId, sessionCookies);
        response.then()
                .statusCode(HttpStatus.SC_NOT_FOUND);
    }
}
