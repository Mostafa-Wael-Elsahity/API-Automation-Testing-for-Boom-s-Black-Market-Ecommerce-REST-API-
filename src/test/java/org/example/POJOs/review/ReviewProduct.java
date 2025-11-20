package org.example.POJOs.review;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ReviewProduct {
    private int id;
    private String name;
    private String description;
    private String price;
    private int stock;
    private String categoryName;
    private String supplierName;
    private String thumbnail;
}
