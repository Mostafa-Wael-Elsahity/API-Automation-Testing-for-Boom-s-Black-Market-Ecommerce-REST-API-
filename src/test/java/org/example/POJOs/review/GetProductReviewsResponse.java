package org.example.POJOs.review;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GetProductReviewsResponse {
    private int page;
    private int count;
    private int totalResults;
    private List<Review> reviews;
}
