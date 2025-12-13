package org.example.POJOs.order;

import lombok.*;
import lombok.experimental.Accessors;
import org.example.POJOs.product.Product;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class OrderItemResponse {
    private int quantity;
    private Product product;
}
