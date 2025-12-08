package org.example.test_layer;

import io.qameta.allure.Description;
import io.qameta.allure.Story;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.POJOs.customer.Customer;
import org.example.base.BaseTest;
import org.example.clients.CustomerClient;
import org.example.data_providers.AuthDataProvider;
import org.example.data_providers.CustomerDataProvider;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.InputStream;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchema;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

public class CustomerTest extends BaseTest {

    // happy path
    @Story("Customer's Data")
    @Description("authorized to get customer's data successfully")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void authorizedToGetCustomerData(String username, String password){
        // step 1 : login successfully
        Response successfullyLogin = new AuthTests().successfullyLogin(username,password);
        int customerId = successfullyLogin.jsonPath().getInt("customer.id");
        Cookies sessionCookies = successfullyLogin.getDetailedCookies();
        CustomerClient customerClient = new CustomerClient();
        // step 2 : get customer data
        Response response = customerClient.getCustomer(customerId, sessionCookies);
        InputStream schema = getClass().getClassLoader().getResourceAsStream("schemas/customer-schema.json");
        Assert.assertNotNull(schema);

        response.then()
                .log()
                .all()
                .statusCode(HttpStatus.SC_OK)
                .body(matchesJsonSchema(schema));
        Customer customer = response.as(Customer.class);
        assertThat(customer.getId(), equalTo((long)customerId));
    }

    @Story("Update Customer's data")
    @Description("authorized to update customer details successfully by customer ID")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void updateCustomerDetails(String username, String password){
        // step 1 : login successfully
        Response successfullyLogin = new AuthTests().successfullyLogin(username,password);
        int customerId = successfullyLogin.jsonPath().getInt("customer.id");
        Cookies sessionCookies = successfullyLogin.getDetailedCookies();

        Customer customer = new Customer();
        customer.setName(faker.name().fullName());
        customer.setUsername(faker.name().username());
        customer.setEmail(faker.internet().emailAddress());
        customer.setPhone(faker.phoneNumber().phoneNumber());
        customer.setPassword(password);

        CustomerClient customerClient = new CustomerClient();
        Response response = customerClient.updateCustomerDetails(customerId, customer, sessionCookies);
        InputStream schema = getClass().getClassLoader().getResourceAsStream("schemas/customer-schema.json");
        Assert.assertNotNull(schema);
        response.then()
                .log()
                .all()
                .statusCode(HttpStatus.SC_OK)
                .body(matchesJsonSchema(schema));

        Customer updatedCustomer = response.as(Customer.class);
        assertThat(updatedCustomer.getId(), equalTo((long)customerId));
        assertThat(updatedCustomer.getName(), equalTo(customer.getName()));
        assertThat(updatedCustomer.getUsername(), equalTo(customer.getUsername()));
        assertThat(updatedCustomer.getEmail(), equalTo(customer.getEmail()));
        assertThat(updatedCustomer.getPhone(), equalTo(customer.getPhone()));
    }

    @Story("Delete Customer")
    @Description("authorized to delete customer successfully by customer ID")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void deleteCustomer(String username, String password){
        // step 1 : login successfully
        Response successfullyLogin = new AuthTests().successfullyLogin(username,password);
        int customerId = successfullyLogin.jsonPath().getInt("customer.id");
        Cookies sessionCookies = successfullyLogin.getDetailedCookies();
        CustomerClient customerClient = new CustomerClient();
        Response response = customerClient.deleteCustomer(customerId, sessionCookies);
        response.then()
                .log()
                .all().
                statusCode(HttpStatus.SC_OK);
    }

    @Story("Get Customer's favorites")
    @Description("Get customer's favorites successfully by customer ID")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void getCustomerFavorites(String username, String password){
        // step 1 : login successfully
        Response successfullyLogin = new AuthTests().successfullyLogin(username,password);
        int customerId = successfullyLogin.jsonPath().getInt("customer.id");
        Cookies sessionCookies = successfullyLogin.getDetailedCookies();
        CustomerClient customerClient = new CustomerClient();
        Response response = customerClient.getCustomerFavorites(customerId, sessionCookies);
        response.then().log().all().statusCode(HttpStatus.SC_OK);
    }

    // sad path
    @Story("Customer's Data")
    @Description("Unable to get customer data by non-existent customer ID")
    @Test(dataProvider = "nonExistCustomerIds", dataProviderClass = CustomerDataProvider.class)
    public void getNonExistentCustomerData(int customerId){
        CustomerClient customerClient = new CustomerClient();
        Cookies sessionCookies = new Cookies();
        Response response = customerClient.getCustomer(customerId, sessionCookies);
        response.then().log().all().statusCode(HttpStatus.SC_NOT_FOUND);
    }

    @Story("Update Customer's data")
    @Description("Unable to update customer details by non-existent customer ID")
    @Test(dataProvider = "nonExistCustomerIds", dataProviderClass = CustomerDataProvider.class)
    public void updateNonExistentCustomerDetails(int customerId){
        Customer customer = new Customer();
        CustomerClient customerClient = new CustomerClient();
        Cookies sessionCookies = new Cookies();
        Response response = customerClient.updateCustomerDetails(customerId, customer, sessionCookies);
        response.then().log().all().statusCode(HttpStatus.SC_NOT_FOUND);
    }

    @Story("Delete Customer")
    @Description("Unable to delete customer by non-existent customer ID")
    @Test(dataProvider = "nonExistCustomerIds", dataProviderClass = CustomerDataProvider.class)
    public void deleteNonExistentCustomer(int customerId){
        CustomerClient customerClient = new CustomerClient();
        Cookies sessionCookies = new Cookies();
        Response response = customerClient.deleteCustomer(customerId, sessionCookies);
        response.then().log().all().statusCode(HttpStatus.SC_NOT_FOUND);
    }

    @Story("Get Customer's favorites")
    @Description("Unable to get customer's favorites by non-existent customer ID")
    @Test(dataProvider = "nonExistCustomerIds", dataProviderClass = CustomerDataProvider.class)
    public void getNonExistentCustomerFavorites(int customerId){
        CustomerClient customerClient = new CustomerClient();
        Cookies sessionCookies = new Cookies();
        Response response = customerClient.getCustomerFavorites(customerId, sessionCookies);
        response.then().log().all().statusCode(HttpStatus.SC_NOT_FOUND);
    }


}
