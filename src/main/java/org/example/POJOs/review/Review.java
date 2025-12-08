package org.example.POJOs.review;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class Review {
    private int id;
    private int customerId;
    private int productId;
    private int orderId;
    private String title;
    private String body;
    private Boolean recommend; // Changed from boolean to Boolean
    private int rating;
    private String createdAt;
    private CustomerDetails customer;
    private ProductDetails product;
}
