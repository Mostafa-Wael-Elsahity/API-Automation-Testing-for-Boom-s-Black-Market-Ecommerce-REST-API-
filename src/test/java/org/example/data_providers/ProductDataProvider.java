package org.example.data_providers;

import com.github.javafaker.Faker;
import org.testng.annotations.DataProvider;

public class ProductDataProvider {

    @DataProvider(name = "productData")
    public Object[][] productData() {
        return new Object[][]{
               // int page, int limit, String category, String supplier, double minPrice, double maxPrice, String orderBy, String order, boolean hideOutOfStock
                {1, 10, "Consumables", "Ferrous Corp", 0, 10000, "id", "asc", false }
        };
    }

    @DataProvider(name = "existProductIds")
    public Object[] existIds(){
        return new Object[]{1,2,3};
    }

    @DataProvider(name = "nonExistProductIds")
    public Object[] nonExistIds(){
        return new Object[]{500,600,700};
    }


    
}
