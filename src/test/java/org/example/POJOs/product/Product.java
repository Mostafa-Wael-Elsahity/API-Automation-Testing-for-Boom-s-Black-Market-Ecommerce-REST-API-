package org.example.POJOs.product;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Accessors(chain = true)
public class Product {

    @JsonProperty("id")
    private int id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("numOfTimesOrdered")
    private int numOfTimesOrdered;

    @JsonProperty("totalUnitsOrdered")
    private Integer totalUnitsOrdered; // Changed to Integer to allow nulls

    @JsonProperty("totalRatings")
    @JsonAlias("numOfReviews") // Maps both "totalRatings" and "numOfReviews" to this field
    private Integer totalRatings; // Changed to Integer to allow nulls

    @JsonProperty("averageRating")
    private String averageRating;

    @JsonProperty("description")
    private String description;

    @JsonProperty("price")
    private Double price;

    @JsonProperty("stock")
    private int stock;

    @JsonProperty("categoryName")
    private String categoryName;

    @JsonProperty("supplierName")
    private String supplierName;

    @JsonProperty("thumbnail")
    private String thumbnail;
}