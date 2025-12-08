package org.example.clients;

import io.qameta.allure.Story;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import org.example.POJOs.address.AddressRequest;
import org.example.POJOs.address.BillingAddressRequest;
import org.example.POJOs.address.ShippingAddressRequest;
import org.example.core.Routes;
import org.example.core.SpecBuilder;

import static io.restassured.RestAssured.given;

public class AddressClient {


    @Story("Create or modify an billing address")
    public Response createOrModifyBillingAddress(int customerId, BillingAddressRequest billingAddressRequest, Cookies sessionCookies) {
        return given(SpecBuilder.getRequestSpec())
                .pathParam("customerId", customerId)
                .cookies(sessionCookies)
                .body(billingAddressRequest)
                .when()
                .post(Routes.Addresses.CREATE_OR_MODIFY)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }

    @Story("Create or modify an shipping address")
    public Response createOrModifyShippingAddress(int customerId, ShippingAddressRequest shippingAddressRequest, Cookies sessionCookies) {
        return given(SpecBuilder.getRequestSpec())
                .pathParam("customerId", customerId)
                .cookies(sessionCookies)
                .body(shippingAddressRequest)
                .when()
                .post(Routes.Addresses.CREATE_OR_MODIFY)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }


    @Story("Delete an address")
    public Response deleteAddress(int customerId, int addressId, Cookies sessionCookies, String addressType) {
        return given(SpecBuilder.getRequestSpec())
                .queryParam("identity", addressType)
                .pathParam("customerId", customerId)
                .pathParam("addressId", addressId)
                .cookies(sessionCookies)
                .when()
                .delete(Routes.Addresses.DELETE)
                .then()
                .spec(SpecBuilder.getResponseSpec())
                .extract()
                .response();
    }
}
