package org.example.POJOs.review;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Review {
    private int id;
    private long customerId;
    private int productId;
    private int orderId;
    private String title;
    private String body;
    private Boolean recommend;
    private int rating;
    private String createdAt;
    private ReviewCustomer customer;
    private ReviewProduct product;
}
