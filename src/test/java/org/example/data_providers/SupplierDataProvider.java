package org.example.data_providers;

import org.testng.annotations.DataProvider;

public class SupplierDataProvider {
    @DataProvider(name = "existSupplierIds")
    public Object[][] getExistSupplierIds() {
        return new Object[][]{
                {1},
                {2},
                {3}
        };
    }

    @DataProvider(name = "nonExistSupplierIds")
    public Object[][] getNonExistSupplierIds() {
        return new Object[][]{
                {99999},
                {0},
                {-1}
        };
    }

}
