package org.example.POJOs.order;

import lombok.*;
import lombok.experimental.Accessors;
import org.example.POJOs.address.Address;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class CreateOrderRequest {
    private Address shippingAddress;
    private Address billingAddress;
    private String status;
    private String paymentMethod;
    private double total;
    private OrderItem item;
}
