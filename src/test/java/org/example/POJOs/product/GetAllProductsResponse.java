package org.example.POJOs.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class GetAllProductsResponse {

    @JsonProperty("page")
    private int page;

    @JsonProperty("count")
    private int count;

    @JsonProperty("totalResults")
    private int totalResults;

    @JsonProperty("products")
    private List<Product> products;
}
