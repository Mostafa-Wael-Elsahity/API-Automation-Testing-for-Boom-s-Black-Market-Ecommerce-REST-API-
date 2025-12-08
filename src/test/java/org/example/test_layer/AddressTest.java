package org.example.test_layer;

import io.qameta.allure.Description;
import io.qameta.allure.Story;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.POJOs.address.Address;
import org.example.POJOs.address.BillingAddressRequest;
import org.example.POJOs.address.ShippingAddressRequest;
import org.example.POJOs.customer.Customer;
import org.example.POJOs.login.LoginUserRequest;
import org.example.base.BaseTest;
import org.example.data_providers.AddressDataProvider;
import org.example.data_providers.AuthDataProvider;
import org.testng.annotations.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AddressTest extends BaseTest {

    private Response getLoggedInCustomer(String username, String password) {
        LoginUserRequest loginUserRequest = new LoginUserRequest()
                .setUsername(username)
                .setPassword(password);
        Response loginUserResponse = authUser.loginUser(loginUserRequest);
        loginUserResponse.then().statusCode(HttpStatus.SC_OK);
        return loginUserResponse;
    }

    public Address createAddress() {
        Address address = new Address();
        address.setAddressLine1(faker.address().streetAddress())
                .setAddressLine2(faker.address().secondaryAddress())
                .setCity(faker.address().city())
                .setCounty(faker.address().state())
                .setPostCode(faker.address().zipCode());
        return address;
    }

    public Response postBillingAddress(int customerId, Address billingAddress, Cookies sessionCookies) {
        BillingAddressRequest billingAddressRequest = new BillingAddressRequest();
        billingAddressRequest.setBillingAddress(billingAddress);
        return addressClient.createOrModifyBillingAddress(customerId, billingAddressRequest, sessionCookies);
    }

    public Response postShippingAddress(int customerId, Address shippingAddress, Cookies sessionCookies) {
        ShippingAddressRequest shippingAddressRequest = new ShippingAddressRequest();
        shippingAddressRequest.setShippingAddress(shippingAddress);
        return addressClient.createOrModifyShippingAddress(customerId, shippingAddressRequest, sessionCookies);
    }

    // happy path
    @Story("Address")
    @Description("Should be able to create billing and shipping addresses successfully")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToCreateAddressSuccessfully(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        Address billingAddress = createAddress();
        Address shippingAddress = createAddress();

        postBillingAddress(customerId, billingAddress, sessionCookies).then().statusCode(HttpStatus.SC_CREATED);
        Response shippingAddressResponse = postShippingAddress(customerId, shippingAddress, sessionCookies);
        shippingAddressResponse.then().statusCode(HttpStatus.SC_CREATED);

        Customer finalCustomerState = shippingAddressResponse.jsonPath().getObject("customer", Customer.class);

        assertThat("Billing address line 1 should match", finalCustomerState.getBillingAddress().getAddressLine1(), equalTo(billingAddress.getAddressLine1()));
        assertThat("Shipping address line 1 should match", finalCustomerState.getShippingAddress().getAddressLine1(), equalTo(shippingAddress.getAddressLine1()));
        assertThat("Billing city should match", finalCustomerState.getBillingAddress().getCity(), equalTo(billingAddress.getCity()));
        assertThat("Shipping city should match", finalCustomerState.getShippingAddress().getCity(), equalTo(shippingAddress.getCity()));
        assertThat("Billing county should match", finalCustomerState.getBillingAddress().getCounty(), equalTo(billingAddress.getCounty()));
        assertThat("Shipping county should match", finalCustomerState.getShippingAddress().getCounty(), equalTo(shippingAddress.getCounty()));
        assertThat("Billing postcode should match", finalCustomerState.getBillingAddress().getPostCode(), equalTo(billingAddress.getPostCode()));
        assertThat("Shipping postcode should match", finalCustomerState.getShippingAddress().getPostCode(), equalTo(shippingAddress.getPostCode()));
        assertThat("Billing address ID should not be null", finalCustomerState.getBillingAddress().getId(), notNullValue());
        assertThat("Shipping address ID should not be null", finalCustomerState.getShippingAddress().getId(), notNullValue());
    }

    @Story("Address")
    @Description("Authorized user should be able to modify the billing address only")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToModifyBillingAddressOnly(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        // Setup: Create initial billing and shipping addresses
        postBillingAddress(customerId, createAddress(), sessionCookies);
        Response initialShippingResponse = postShippingAddress(customerId, createAddress(), sessionCookies);
        String originalShippingAddressLine1 = initialShippingResponse.jsonPath().getObject("customer", Customer.class).getShippingAddress().getAddressLine1();


        // Action: Modify only the billing address
        Address modifiedBillingAddress = createAddress();
        Response modifyAddressResponse = postBillingAddress(customerId, modifiedBillingAddress, sessionCookies);
        modifyAddressResponse.then().statusCode(HttpStatus.SC_CREATED);
        Customer modifiedCustomer = modifyAddressResponse.jsonPath().getObject("customer", Customer.class);

        // Assertion: Verify billing address changed and shipping address did not
        assertThat("Billing address should be updated", modifiedCustomer.getBillingAddress().getAddressLine1(), equalTo(modifiedBillingAddress.getAddressLine1()));
        assertThat("Shipping address should not be changed", modifiedCustomer.getShippingAddress().getAddressLine1(), equalTo(originalShippingAddressLine1));
    }

    @Story("Address")
    @Description("Authorized user should be able to modify the shipping address only")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToModifyShippingAddressOnly(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        // Setup: Create initial billing and shipping addresses
        Response initialBillingResponse = postBillingAddress(customerId, createAddress(), sessionCookies);
        postShippingAddress(customerId, createAddress(), sessionCookies);
        String originalBillingAddressLine1 = initialBillingResponse.jsonPath().getObject("customer", Customer.class).getBillingAddress().getAddressLine1();


        // Action: Modify only the shipping address
        Address modifiedShippingAddress = createAddress();
        Response modifyAddressResponse = postShippingAddress(customerId, modifiedShippingAddress, sessionCookies);
        modifyAddressResponse.then().statusCode(HttpStatus.SC_CREATED);
        Customer modifiedCustomer = modifyAddressResponse.jsonPath().getObject("customer", Customer.class);

        // Assertion: Verify shipping address changed and billing address did not
        assertThat("Shipping address should be updated", modifiedCustomer.getShippingAddress().getAddressLine1(), equalTo(modifiedShippingAddress.getAddressLine1()));
        assertThat("Billing address should not be changed", modifiedCustomer.getBillingAddress().getAddressLine1(), equalTo(originalBillingAddressLine1));
    }

    @Story("Address")
    @Description("Authorized user should be able to delete an billing address successfully")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToDeleteBillingAddressSuccessfully(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        Response createAddressResponse = postBillingAddress(customerId, createAddress(), sessionCookies);
        int addressId = createAddressResponse.jsonPath().getObject("customer", Customer.class).getBillingAddress().getId();
        Response deleteAddressResponse = addressClient.deleteAddress(customerId, addressId, sessionCookies, "billingAddressId");
        deleteAddressResponse.then().statusCode(HttpStatus.SC_OK);
    }

    @Story("Address")
    @Description("Authorized user should be able to delete an shipping address successfully")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToDeleteShippingAddressSuccessfully(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();
        Response createAddressResponse = postShippingAddress(customerId, createAddress(), sessionCookies);
        int addressId = createAddressResponse.jsonPath().getObject("customer", Customer.class).getShippingAddress().getId();
        Response deleteAddressResponse = addressClient.deleteAddress(customerId, addressId, sessionCookies, "shippingAddressId");
        deleteAddressResponse.then().statusCode(HttpStatus.SC_OK);
    }

    // sad path
    @Story("Address")
    @Description("Should not be able to create an address with invalid data")
    @Test(dataProvider = "loginAndAddressData", dataProviderClass = AddressDataProvider.class)
    public void shouldNotBeAbleToCreateAddressWithInvalidData(String username, String password, Address billingAddress, String errorMessage) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        Response createAddressResponse = postBillingAddress(customerId, billingAddress, sessionCookies);
        createAddressResponse.then().statusCode(HttpStatus.SC_BAD_REQUEST);
        createAddressResponse.then().body("error.info", equalTo(errorMessage)); // Corrected to check error.info
    }


    @Story("Address")
    @Description("Should not be able to delete an address that does not exist")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotAbleToDeleteAnAddressThatDoesNotExist(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        Cookies sessionCookies = loggedInUser.getDetailedCookies();
        Response deleteAddressResponse = addressClient.deleteAddress(customerId, 1, sessionCookies, "billingAddressId");
        deleteAddressResponse.then().statusCode(HttpStatus.SC_NOT_FOUND);
        deleteAddressResponse.then().body("error.info", equalTo("Address not found on your account."));
    }

    @Story("Address")
    @Description("Unauthorized user should not be able to delete an billing address")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public  void shouldNotBeAbleToDeleteAddressAsUnauthorizedUser(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        Cookies sessionCookies = loggedInUser.getDetailedCookies();
        Address billingAddress = createAddress();
        Response createAddressResponse = postBillingAddress(loggedInUser.jsonPath().getInt("customer.id"), billingAddress, sessionCookies);
        createAddressResponse.then().statusCode(HttpStatus.SC_CREATED);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        int addressId = createAddressResponse.jsonPath().getObject("customer", Customer.class).getBillingAddress().getId();
        Response deleteAddressResponse = addressClient.deleteAddress(customerId, addressId, new Cookies(), "billingAddressId");
        deleteAddressResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);
        deleteAddressResponse.then().body("error.info", equalTo("Unauthorized"));
    }

    @Story("Address")
    @Description("Unauthorized user should not be able to delete an shipping address")
    @Test(dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToDeleteShippingAddressAsUnauthorizedUser(String username, String password) {
        Response loggedInUser = getLoggedInCustomer(username, password);
        Cookies sessionCookies = loggedInUser.getDetailedCookies();

        Address shippingAddress = createAddress();
        Response createAddressResponse = postShippingAddress(loggedInUser.jsonPath().getInt("customer.id"), shippingAddress, sessionCookies);
        createAddressResponse.then().statusCode(HttpStatus.SC_CREATED);
        int customerId = loggedInUser.jsonPath().getInt("customer.id");
        int addressId = createAddressResponse.jsonPath().getObject("customer", Customer.class).getShippingAddress().getId();
        Response deleteAddressResponse = addressClient.deleteAddress(customerId, addressId, new Cookies(), "shippingAddressId");
        deleteAddressResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);
        deleteAddressResponse.then().body("error.info", equalTo("Unauthorized"));
    }



}
