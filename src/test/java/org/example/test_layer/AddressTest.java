package org.example.test_layer;

import io.qameta.allure.*;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.POJOs.address.Address;
import org.example.POJOs.address.BillingAddressRequest;
import org.example.POJOs.address.ShippingAddressRequest;
import org.example.POJOs.customer.Customer;
import org.example.base.BaseTest;
import org.example.context.auth.AuthContext;
import org.example.data_providers.AddressDataProvider;
import org.example.data_providers.AuthDataProvider;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;


@Epic("E-commerce")
@Feature("Address")
public class AddressTest extends BaseTest {

    public Address createAddress() {
        String addressLine1 = faker.address().streetAddress();
        String addressLine2 = faker.address().secondaryAddress();
        String city = faker.address().city();
        String county = faker.address().state();
        String postCode = faker.address().zipCode();

        Address address = new Address();
        address.setAddressLine1(addressLine1)
                .setAddressLine2(addressLine2)
                .setCity(city)
                .setCounty(county)
                .setPostCode(postCode);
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
    @Severity(SeverityLevel.CRITICAL)
    @Test(priority = 1, groups = {"smoke", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToCreateAddressSuccessfully(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        Address billingAddress = createAddress();
        Address shippingAddress = createAddress();

        postBillingAddress(AuthContext.getCustomerId(), billingAddress, AuthContext.getSessionCookies()).then().statusCode(HttpStatus.SC_CREATED);
        Response shippingAddressResponse = postShippingAddress(AuthContext.getCustomerId(), shippingAddress, AuthContext.getSessionCookies());
        shippingAddressResponse.then().statusCode(HttpStatus.SC_CREATED);

        Customer finalCustomerState = shippingAddressResponse.jsonPath().getObject("customer", Customer.class);

        assertThat(finalCustomerState.getBillingAddress().getAddressLine1())
                .as("Billing address line 1 should match")
                .isEqualTo(billingAddress.getAddressLine1());
        assertThat(finalCustomerState.getShippingAddress().getAddressLine1())
                .as("Shipping address line 1 should match")
                .isEqualTo(shippingAddress.getAddressLine1());
        assertThat(finalCustomerState.getBillingAddress().getCity())
                .as("Billing city should match")
                .isEqualTo(billingAddress.getCity());
        assertThat(finalCustomerState.getShippingAddress().getCity())
                .as("Shipping city should match")
                .isEqualTo(shippingAddress.getCity());
        assertThat(finalCustomerState.getBillingAddress().getCounty())
                .as("Billing county should match")
                .isEqualTo(billingAddress.getCounty());
        assertThat(finalCustomerState.getShippingAddress().getCounty())
                .as("Shipping county should match")
                .isEqualTo(shippingAddress.getCounty());
        assertThat(finalCustomerState.getBillingAddress().getPostCode())
                .as("Billing postcode should match")
                .isEqualTo(billingAddress.getPostCode());
        assertThat(finalCustomerState.getShippingAddress().getPostCode())
                .as("Shipping postcode should match")
                .isEqualTo(shippingAddress.getPostCode());
        assertThat(finalCustomerState.getBillingAddress().getId())
                .as("Billing address ID should not be null")
                .isNotNull();
        assertThat(finalCustomerState.getShippingAddress().getId())
                .as("Shipping address ID should not be null")
                .isNotNull();
    }

    @Story("Address")
    @Description("Authorized user should be able to modify the billing address only")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 2, groups = {"sanity", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToModifyBillingAddressOnly(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        // Setup: Create initial billing and shipping addresses
        postBillingAddress(AuthContext.getCustomerId(), createAddress(), AuthContext.getSessionCookies()).then().statusCode(HttpStatus.SC_CREATED);
        Response initialShippingResponse = postShippingAddress(AuthContext.getCustomerId(), createAddress(), AuthContext.getSessionCookies());
        initialShippingResponse.then().statusCode(HttpStatus.SC_CREATED);
        String originalShippingAddressLine1 = initialShippingResponse.jsonPath().getObject("customer", Customer.class).getShippingAddress().getAddressLine1();


        // Action: Modify only the billing address
        Address modifiedBillingAddress = createAddress();
        Response modifyAddressResponse = postBillingAddress(AuthContext.getCustomerId(), modifiedBillingAddress, AuthContext.getSessionCookies());
        modifyAddressResponse.then().statusCode(HttpStatus.SC_CREATED);
        Customer modifiedCustomer = modifyAddressResponse.jsonPath().getObject("customer", Customer.class);

        // Assertion: Verify billing address changed and shipping address did not
        assertThat(modifiedCustomer.getBillingAddress().getAddressLine1())
                .as("Billing address should be updated")
                .isEqualTo(modifiedBillingAddress.getAddressLine1());
        assertThat(modifiedCustomer.getShippingAddress().getAddressLine1())
                .as("Shipping address should not be changed")
                .isEqualTo(originalShippingAddressLine1);
    }

    @Story("Address")
    @Description("Authorized user should be able to modify the shipping address only")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 3, groups = {"sanity", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToModifyShippingAddressOnly(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        // Setup: Create initial billing and shipping addresses
        Response initialBillingResponse = postBillingAddress(AuthContext.getCustomerId(), createAddress(), AuthContext.getSessionCookies());
        initialBillingResponse.then().statusCode(HttpStatus.SC_CREATED);
        postShippingAddress(AuthContext.getCustomerId(), createAddress(), AuthContext.getSessionCookies()).then().statusCode(HttpStatus.SC_CREATED);
        String originalBillingAddressLine1 = initialBillingResponse.jsonPath().getObject("customer", Customer.class).getBillingAddress().getAddressLine1();


        // Action: Modify only the shipping address
        Address modifiedShippingAddress = createAddress();
        Response modifyAddressResponse = postShippingAddress(AuthContext.getCustomerId(), modifiedShippingAddress, AuthContext.getSessionCookies());
        modifyAddressResponse.then().statusCode(HttpStatus.SC_CREATED);
        Customer modifiedCustomer = modifyAddressResponse.jsonPath().getObject("customer", Customer.class);

        // Assertion: Verify shipping address changed and billing address did not
        assertThat(modifiedCustomer.getShippingAddress().getAddressLine1())
                .as("Shipping address should be updated")
                .isEqualTo(modifiedShippingAddress.getAddressLine1());
        assertThat(modifiedCustomer.getBillingAddress().getAddressLine1())
                .as("Billing address should not be changed")
                .isEqualTo(originalBillingAddressLine1);
    }

    @Story("Address")
    @Description("Authorized user should be able to delete an billing address successfully")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 4, groups = {"sanity", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToDeleteBillingAddressSuccessfully(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        Response createAddressResponse = postBillingAddress(AuthContext.getCustomerId(), createAddress(), AuthContext.getSessionCookies());
        createAddressResponse.then().statusCode(HttpStatus.SC_CREATED);
        int addressId = createAddressResponse.jsonPath().getObject("customer", Customer.class).getBillingAddress().getId();
        Response deleteAddressResponse = addressClient.deleteAddress(AuthContext.getCustomerId(), addressId, AuthContext.getSessionCookies(), "billingAddressId");
        deleteAddressResponse.then().statusCode(HttpStatus.SC_OK);
    }

    @Story("Address")
    @Description("Authorized user should be able to delete an shipping address successfully")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 5, groups = {"sanity", "regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldBeAbleToDeleteShippingAddressSuccessfully(String username, String password) {
        new AuthTests().successfullyLogin(username, password);
        Response createAddressResponse = postShippingAddress(AuthContext.getCustomerId(), createAddress(), AuthContext.getSessionCookies());
        createAddressResponse.then().statusCode(HttpStatus.SC_CREATED);
        int addressId = createAddressResponse.jsonPath().getObject("customer", Customer.class).getShippingAddress().getId();
        Response deleteAddressResponse = addressClient.deleteAddress(AuthContext.getCustomerId(), addressId, AuthContext.getSessionCookies(), "shippingAddressId");
        deleteAddressResponse.then().statusCode(HttpStatus.SC_OK);
    }

    // sad path
    @Story("Address")
    @Description("Should not be able to create an address with invalid data")
    @Severity(SeverityLevel.MINOR)
    @Test(priority = 6, groups = {"regression"}, dataProvider = "loginAndAddressData", dataProviderClass = AddressDataProvider.class)
    public void shouldNotBeAbleToCreateAddressWithInvalidData(String username, String password, Address billingAddress, String errorMessage) {
        new AuthTests().successfullyLogin(username, password);

        Response createAddressResponse = postBillingAddress(AuthContext.getCustomerId(), billingAddress, AuthContext.getSessionCookies());
        createAddressResponse.then().statusCode(HttpStatus.SC_BAD_REQUEST);

        assertThat(createAddressResponse.jsonPath().getString("error.info"))
                .as("Error message should match expected")
                .isEqualTo(errorMessage);
    }


    @Story("Address")
    @Description("Should not be able to delete an address that does not exist")
    @Severity(SeverityLevel.MINOR)
    @Test(priority = 7, groups = {"regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotAbleToDeleteAnAddressThatDoesNotExist(String username, String password) {
        new AuthTests().successfullyLogin(username, password);
        Response deleteAddressResponse = addressClient.deleteAddress(AuthContext.getCustomerId(), 1, AuthContext.getSessionCookies(), "billingAddressId");
        deleteAddressResponse.then().statusCode(HttpStatus.SC_NOT_FOUND);

        assertThat(deleteAddressResponse.jsonPath().getString("error.info"))
                .as("Error message should indicate address not found")
                .isEqualTo("Address not found on your account.");
    }

    @Story("Address")
    @Description("Unauthorized user should not be able to delete an billing address")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 8, groups = {"regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToDeleteAddressAsUnauthorizedUser(String username, String password) {
        new AuthTests().successfullyLogin(username, password);
        Address billingAddress = createAddress();
        Response createAddressResponse = postBillingAddress(AuthContext.getCustomerId(), billingAddress, AuthContext.getSessionCookies());
        createAddressResponse.then().statusCode(HttpStatus.SC_CREATED);

        int addressId = createAddressResponse.jsonPath().getObject("customer", Customer.class).getBillingAddress().getId();
        Response deleteAddressResponse = addressClient.deleteAddress(AuthContext.getCustomerId(), addressId, new Cookies(), "billingAddressId");
        deleteAddressResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);

        assertThat(deleteAddressResponse.jsonPath().getString("error.info"))
                .as("Error message should be Unauthorized")
                .isEqualTo("Unauthorized");
    }

    @Story("Address")
    @Description("Unauthorized user should not be able to delete an shipping address")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 9, groups = {"regression"}, dataProvider = "loginDataWithValidCredentials", dataProviderClass = AuthDataProvider.class)
    public void shouldNotBeAbleToDeleteShippingAddressAsUnauthorizedUser(String username, String password) {
        new AuthTests().successfullyLogin(username, password);

        Address shippingAddress = createAddress();
        Response createAddressResponse = postShippingAddress(AuthContext.getCustomerId(), shippingAddress, AuthContext.getSessionCookies());
        createAddressResponse.then().statusCode(HttpStatus.SC_CREATED);

        int addressId = createAddressResponse.jsonPath().getObject("customer", Customer.class).getShippingAddress().getId();
        Response deleteAddressResponse = addressClient.deleteAddress(AuthContext.getCustomerId(), addressId, new Cookies(), "shippingAddressId");
        deleteAddressResponse.then().statusCode(HttpStatus.SC_UNAUTHORIZED);

        assertThat(deleteAddressResponse.jsonPath().getString("error.info"))
                .as("Error message should be Unauthorized")
                .isEqualTo("Unauthorized");
    }


}
