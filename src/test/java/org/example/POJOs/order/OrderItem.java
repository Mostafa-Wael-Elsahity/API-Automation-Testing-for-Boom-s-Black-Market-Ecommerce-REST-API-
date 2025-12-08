package org.example.POJOs.order;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class OrderItem {
    private int productId;
    private double price;
    private int quantity;
}
