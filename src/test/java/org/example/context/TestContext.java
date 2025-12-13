package org.example.context;

import org.example.context.address.AddressContext;
import org.example.context.auth.AuthContext;
import org.example.context.customer.CustomerContext;
import org.example.context.order.OrderContext;
import org.example.context.product.ProductContext;
import org.example.context.review.ReviewContext;

/**
 * A thread-safe container for storing objects generated and used during a test run.
 * Using ThreadLocal ensures that even when tests are run in parallel, each test
 * has its own separate copy of the data, preventing race conditions.
 */
public class TestContext {

    /**
     * CRITICAL: Removes all objects from the current thread's storage.
     * This must be called after each test (e.g., in an @AfterMethod) to prevent
     * memory leaks and data from one test polluting another.
     */
    public static void clear() {
        AuthContext.clear();
        CustomerContext.clear();
        ProductContext.clear();
        OrderContext.clear();
        ReviewContext.clear();
        AddressContext.clear();
    }
}
