package org.example.POJOs.review;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.example.POJOs.product.Product;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class CreateReviewRequest {

    @JsonProperty("id")
    private int id;

    @JsonProperty("customerId")
    private int customerId;

    @JsonProperty("productId")
    private int productId;

    @JsonProperty("orderId")
    private int orderId;

    @JsonProperty("title")
    private String title;

    @JsonProperty("body")
    private String body;

    @JsonProperty("recommend")
    private boolean recommend;

    @JsonProperty("rating")
    private int rating;

    @JsonProperty("createdAt")
    private String createdAt;

    @JsonProperty("customer")
    private ReviewCustomer customer;

    @JsonProperty("product")
    private Product product;
}
