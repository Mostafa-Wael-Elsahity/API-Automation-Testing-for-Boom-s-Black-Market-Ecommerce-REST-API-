package org.example.POJOs.cart;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.example.POJOs.product.Product;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Accessors(chain = true)
public class CartItem {

    @JsonProperty("quantity")
    private int quantity;

    @JsonProperty("product")
    private Product product;
}
