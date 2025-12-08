package org.example.POJOs.review;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class CreateReviewRequest {
    private int customerId;
    private int productId;
    private int orderId;
    private String title;
    private String body;
    private boolean recommend;
    private int rating;
}
