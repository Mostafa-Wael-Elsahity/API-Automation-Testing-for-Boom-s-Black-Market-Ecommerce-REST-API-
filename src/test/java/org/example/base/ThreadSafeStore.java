package org.example.base;

import org.example.clients.*;

/**
 * A thread-safe storage class to hold instances of API clients.
 * This ensures that each test thread gets its own separate instance of each client,
 * preventing state from leaking between tests when running in parallel.
 */
public class ThreadSafeStore {

    // Use ThreadLocal to ensure each thread has its own copy of the clients
    private static final ThreadLocal<AddressClient> addressClient = ThreadLocal.withInitial(AddressClient::new);
    private static final ThreadLocal<AuthUser> authUser = ThreadLocal.withInitial(AuthUser::new);
    private static final ThreadLocal<CartClient> cartClient = ThreadLocal.withInitial(CartClient::new);
    private static final ThreadLocal<CategoriesClient> categoriesClient = ThreadLocal.withInitial(CategoriesClient::new);
    private static final ThreadLocal<CustomerClient> customerClient = ThreadLocal.withInitial(CustomerClient::new);
    private static final ThreadLocal<OrderClient> orderClient = ThreadLocal.withInitial(OrderClient::new);
    private static final ThreadLocal<ProductClient> productClient = ThreadLocal.withInitial(ProductClient::new);
    private static final ThreadLocal<ReviewClient> reviewClient = ThreadLocal.withInitial(ReviewClient::new);
    private static final ThreadLocal<SuppliersClient> suppliersClient = ThreadLocal.withInitial(SuppliersClient::new);
    private static final ThreadLocal<WishlistClient> wishlistClient = ThreadLocal.withInitial(WishlistClient::new);

    // Public static methods to get the client instance for the current thread
    public static AddressClient addressClient() {
        return addressClient.get();
    }

    public static AuthUser authUser() {
        return authUser.get();
    }

    public static CartClient cartClient() {
        return cartClient.get();
    }

    public static CategoriesClient categoriesClient() {
        return categoriesClient.get();
    }

    public static CustomerClient customerClient() {
        return customerClient.get();
    }

    public static OrderClient orderClient() {
        return orderClient.get();
    }

    public static ProductClient productClient() {
        return productClient.get();
    }

    public static ReviewClient reviewClient() {
        return reviewClient.get();
    }

    public static SuppliersClient suppliersClient() {
        return suppliersClient.get();
    }

    public static WishlistClient wishlistClient() {
        return wishlistClient.get();
    }
}
