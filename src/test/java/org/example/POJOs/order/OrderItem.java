package org.example.POJOs.order;

import lombok.*;
import lombok.experimental.Accessors;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class OrderItem {
    private int productId;
    private double price;
    private int quantity;
}
