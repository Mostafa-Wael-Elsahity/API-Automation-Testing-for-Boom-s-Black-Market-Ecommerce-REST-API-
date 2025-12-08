package org.example.core;

public final class Routes {

    private Routes() {
        // Prevent instantiation
    }

    public static final String API_BASE = "/api";

    public static final class Auth {
        private Auth() {}
        public static final String LOGIN = API_BASE + "/login";
        public static final String SIGNUP = API_BASE + "/signup";
        public static final String LOGOUT = API_BASE + "/logout";
    }

    public static final class Products {
        private Products() {}
        public static final String GET_ALL = API_BASE + "/products";
        public static final String GET_BY_ID = API_BASE + "/products/{productId}";
    }

    public static final class Reviews {
        private Reviews() {}
        public static final String GET_ALL = API_BASE + "/reviews";
        public static final String GET_ALL_FOR_PRODUCT = API_BASE + "/products/{productId}/reviews";
        public static final String GET_ALL_BY_CUSTOMER = API_BASE + "/customers/{customerId}/reviews";
        public static final String GET_BY_ID = API_BASE + "/reviews/{reviewId}";
        public static final String POST_NEW = API_BASE + "/reviews";
        public static final String UPDATE = API_BASE + "/reviews/{reviewId}";
        public static final String DELETE = API_BASE + "/reviews/{reviewId}";
    }

    public static final class Customers {
        private Customers() {}
        public static final String GET_BY_ID = API_BASE + "/customers/{customerId}";
        public static final String GET_FAVORITES = API_BASE + "/customers/{customerId}/reviews";
        public static final String UPDATE_DETAILS = API_BASE + "/customers/{customerId}";
        public static final String DELETE = API_BASE + "/customers/{customerId}";
    }

    public static final class Cart {
        private Cart() {}
        public static final String GET_ITEMS = API_BASE + "/customers/{customerId}/cart";
        public static final String UPDATE_ITEMS = API_BASE + "/customers/{customerId}/cart";
    }

    public static final class Wishlist {
        private Wishlist() {}
        public static final String GET_ITEMS = API_BASE + "/customers/{customerId}/wishlist";
        public static final String UPDATE_ITEMS = API_BASE + "/customers/{customerId}/wishlist";
    }

    public static final class Orders {
        private Orders() {}
        public static final String GET_ALL = API_BASE + "/customers/{customerId}/orders";
        public static final String CREATE_NEW = API_BASE + "/customers/{customerId}/orders";
        public static final String GET_SINGLE = API_BASE + "/customers/{customerId}/orders/{orderId}";
        public static final String DELETE = API_BASE + "/customers/{customerId}/orders/{orderId}";
    }

    public static final class Addresses {
        private Addresses() {}
        public static final String CREATE_OR_MODIFY = API_BASE + "/customers/{customerId}/addresses";
        public static final String DELETE = API_BASE + "/customers/{customerId}/addresses/{addressId}";
    }

    public static final class Categories {
        private Categories() {}
        public static final String GET_ALL = API_BASE + "/categories";
    }

    public static final class Suppliers {
        private Suppliers() {}
        public static final String GET_ALL = API_BASE + "/suppliers";
    }
}
