package org.example.POJOs.review;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.example.POJOs.customer.Customer;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GetCustomerReviewsResponse {

    @JsonProperty("customer")
    private Customer customer;

    @JsonProperty("count")
    private int count;

    @JsonProperty("totalResults")
    private int totalResults;

    @JsonProperty("page")
    private int page;

    @JsonProperty("reviews")
    private List<Review> reviews;
}