package org.example.data_providers;

import org.example.POJOs.address.Address;
import org.testng.annotations.DataProvider;

public class AddressDataProvider {

    @DataProvider(name = "addressDataWithInvalidData")
    public Object[][] addressDataWithInvalidData() {
        return new Object[][]{
                {new Address().setAddressLine1(null).setAddressLine2("any").setCity("any").setCounty("any").setPostCode("any"), "Argument `addressLine1` must not be null."},
                {new Address().setAddressLine1("any").setAddressLine2("any").setCity(null).setCounty("any").setPostCode("any"), "Argument `city` must not be null."},
                {new Address().setAddressLine1("any").setAddressLine2("any").setCity("any").setCounty("any").setPostCode(null), "Argument `postcode` must not be null."}
        };
    }

    @DataProvider(name = "loginAndAddressData")
    public Object[][] loginAndAddressData() {
        Object[][] loginData = new AuthDataProvider().loginDataWithValidCredentials();
        Object[][] addressData = addressDataWithInvalidData();
        Object[][] combinedData = new Object[loginData.length * addressData.length][4]; // Corrected to 4 columns
        int index = 0;
        for (Object[] login : loginData) {
            for (Object[] address : addressData) {
                combinedData[index][0] = login[0]; // username
                combinedData[index][1] = login[1]; // password
                combinedData[index][2] = address[0]; // invalid Address object
                combinedData[index][3] = address[1]; // error message
                index++;
            }
        }
        return combinedData;
    }
}