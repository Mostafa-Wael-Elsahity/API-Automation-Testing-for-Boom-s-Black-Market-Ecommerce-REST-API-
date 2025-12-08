package org.example.POJOs.review;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class ProductDetails {
    private int id;
    private String name;
    private String description;
    private String price;
    private int stock;
    private String categoryName;
    private String supplierName;
    private String thumbnail;
}
