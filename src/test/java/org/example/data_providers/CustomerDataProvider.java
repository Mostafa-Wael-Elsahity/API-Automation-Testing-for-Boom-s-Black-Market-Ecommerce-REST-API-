package org.example.data_providers;

import org.testng.annotations.DataProvider;

public class CustomerDataProvider {
    @DataProvider(name = "customerData")
    public Object[][] customerData() {
        return new Object[][]{
                {"Alex", "alexnes", "alex@example.com", "1234567890", "password123"},
                {"Maria", "mariad", "maria@example.com", "0987654321", "securepass"}
        };
    }

    @DataProvider(name = "customerUpdateData")
    public Object[][] customerUpdateData() {
        return new Object[][]{
                {"UpdatedName", "updatedusername", "updated@example.com", "1122334455", "newpassword"}
        };
    }

    @DataProvider(name = "existCustomerIds")
    public Object[] existCustomerIds(){
        return new Object[]{98827384};
    }

    @DataProvider(name = "nonExistCustomerIds")
    public Object[] nonExistCustomerIds(){
        return new Object[]{700};
    }

    @DataProvider(name = "updateCustomerData")
    public Object[][] updateCustomerData() {
        return new Object[][]{
                {"Alex", "alexnes", "alex@example.com", "1234567890", "password123"},
                {"Maria", "mariad", "maria@example.com", "0987654321", "securepass"}
        };
    }
}
