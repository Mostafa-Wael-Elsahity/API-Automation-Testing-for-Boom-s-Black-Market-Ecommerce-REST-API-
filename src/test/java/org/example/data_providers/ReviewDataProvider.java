package org.example.data_providers;

import org.testng.annotations.DataProvider;

public class ReviewDataProvider {

    @DataProvider(name = "reviewData")
    public Object[][] reviewData() {
        return new Object[][]{
                {1, 1, 5, "Great product!"},
                {2, 2, 4, "Good value for money."},
                {3, 3, 3, "Average product."},
        };
    }

    @DataProvider(name = "invalidReviewData")
    public Object[][] invalidReviewData() {
        return new Object[][]{
                {1, 1, 6, "Rating too high"}, // Invalid rating
                {1, 1, 0, "Rating too low"},  // Invalid rating
                {1, 1, 5, ""},                // Empty comment
        };
    }

    @DataProvider(name = "existReviewIds")
    public Object[] existReviewIds(){
        return new Object[]{500,600,700};
    }

    @DataProvider(name = "nonExistReviewIds")
    public Object[] nonExistReviewIds(){
        return new Object[]{5000,6000,7000};
    }

}
