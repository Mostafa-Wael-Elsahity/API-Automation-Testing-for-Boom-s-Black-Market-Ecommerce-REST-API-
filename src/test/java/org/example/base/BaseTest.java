package org.example.base;

import com.github.javafaker.Faker;
import org.example.clients.*;
import org.example.context.TestContext;
import org.testng.annotations.AfterMethod;

/**
 * The base class for all test classes in the framework.
 * It provides thread-safe instances of all API clients, ensuring test isolation
 * and preventing state conflicts when running tests in parallel.
 *
 * Test classes should extend this class to inherit the client instances.
 */
public class BaseTest {

    // Provide protected, non-static client instances for use in subclasses.
    // These methods call the ThreadSafeStore to get the correct instance for the current thread.
    protected AddressClient addressClient = ThreadSafeStore.addressClient();
    protected AuthUser authUser = ThreadSafeStore.authUser();
    protected CartClient cartClient = ThreadSafeStore.cartClient();
    protected CategoriesClient categoriesClient = ThreadSafeStore.categoriesClient();
    protected CustomerClient customerClient = ThreadSafeStore.customerClient();
    protected OrderClient orderClient = ThreadSafeStore.orderClient();
    protected ProductClient productClient = ThreadSafeStore.productClient();
    protected ReviewClient reviewClient = ThreadSafeStore.reviewClient();
    protected SuppliersClient suppliersClient = ThreadSafeStore.suppliersClient();
    protected WishlistClient wishlistClient = ThreadSafeStore.wishlistClient();
    protected Faker faker = new Faker();

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        TestContext.clear();
    }
}
