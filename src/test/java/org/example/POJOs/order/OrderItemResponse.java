package org.example.POJOs.order;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.example.POJOs.product.Product;

@Getter
@Setter
@Accessors(chain = true)
public class OrderItemResponse {
    private int quantity;
    private Product product;
}
