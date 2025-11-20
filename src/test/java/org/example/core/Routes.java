package org.example.core;

import java.net.URI;

public class Routes {
    // auth
    public static final String LOGIN_USER = "/api/login";
    public static final String SIGNUP_USER = "/api/signup";
    public static final String LOGOUT_USER = "/api/logout";


    // product
    public static final String GET_ALL_PRODUCTS = "/api/products";
    public static final String GET_PRODUCT_BY_ID = "/api/products/{productId}";

    // review
    public static final String GET_ALL_REVIEWS = "/api/reviews";
    public static final String Get_ALL_REVIEWS_FOR_A_SPECIFIC_PRODUCT = "/api/products/{productId}/reviews";
    public static final String GET_ALL_REVIEWS_POSTED_BY_A_CUSTOMER = "/api/customers/{customerId}/reviews";
    public static final String GET_REVIEW_BY_ID = "/api/reviews/{reviewId}";
    public static final String POST_A_NEW_REVIEW = "/api/reviews";
    public static final String UPDATE_A_REVIEW = "/api/reviews/{reviewId}";
    public static final String DELETE_A_REVIEW = "/api/reviews/{reviewId}";

    // customer
    public static final String GET_CUSTOMER_BY_ID = "/api/customers/{customerId}";
    public static final String GET_CUSTOMER_Favorites = "/api/customers/{customerId}/reviews";
    public static final String UPDATE_CUSTOMER_DETAILS = "/api/customers/{customerId}";
    public static final String DELETE_CUSTOMER = "/api/customers/{customerId}";

    // cart
    public static final String GET_CUSTOMER_CART_ITEMS = "/api/customers/{customerId}/cart";
    public static final String UPDATE_CUSTOMER_CART_ITEMS = "/api/customers/{customerId}/cart";

    // Wishlist
    public static final String GET_CUSTOMER_WISHLIST_ITEMS = "/api/customers/{customerId}/wishlist";
    public static final String UPDATE_CUSTOMER_WISHLIST_ITEMS = "/api/customers/{customerId}/wishlist";

    // order
    public static final String GET_CUSTOMER_ORDERS = "/api/customers/{customerId}/orders";
    public static final String CREATE_A_NEW_ORDER = "/api/customers/{customerId}/orders";
    public static final String GET_A_SINGLE_ORDER = "/api/customers/{customerId}/orders/{orderId}";

    // Address
    public static final String CREATE_OR_MODIFY_ADDRESS = "/api/customers/{customerId}/addresses";
    public static final String DELETE_ADDRESS = "/api/customers/{customerId}/addresses/{addressId}";

    // category
    public static final String GET_ALL_CATEGORIES = "/api/categories";

    // supplier
    public static final String GET_ALL_SUPPLIERS = "/api/suppliers";




}
