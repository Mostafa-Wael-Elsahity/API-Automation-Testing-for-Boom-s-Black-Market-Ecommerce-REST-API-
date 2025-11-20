package org.example.data_providers;

import com.github.javafaker.Faker;
import org.testng.annotations.DataProvider;

public class ProductDataProvider {

    @DataProvider(name = "productData")
    public Object[][] productData() {
        Faker faker = new Faker();
        return new Object[][]{
                {faker.commerce().productName(), faker.lorem().sentence(), faker.number().randomDouble(2, 10, 1000), faker.number().randomDouble(1, 1, 5), faker.number().numberBetween(1, 100), faker.company().name(), faker.commerce().department()},
                {faker.commerce().productName(), faker.lorem().sentence(), faker.number().randomDouble(2, 10, 1000), faker.number().randomDouble(1, 1, 5), faker.number().numberBetween(1, 100), faker.company().name(), faker.commerce().department()},
                {faker.commerce().productName(), faker.lorem().sentence(), faker.number().randomDouble(2, 10, 1000), faker.number().randomDouble(1, 1, 5), faker.number().numberBetween(1, 100), faker.company().name(), faker.commerce().department()}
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

    @DataProvider(name = "existCustomerIds")
    public Object[] existCustomerIds(){
        return new Object[]{1,2,3};
    }

    @DataProvider(name = "nonExistCustomerIds")
    public Object[] nonExistCustomerIds(){
        return new Object[]{500,600,700};
    }
    
}
