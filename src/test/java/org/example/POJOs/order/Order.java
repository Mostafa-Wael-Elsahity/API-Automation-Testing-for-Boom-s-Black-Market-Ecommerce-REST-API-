package org.example.POJOs.order;

import lombok.*;
import lombok.experimental.Accessors;
import org.example.POJOs.address.Address;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class Order {
    private int id;
    private int customerId;
    private int billingAddressId;
    private int shippingAddressId;
    private String status;
    private String paymentMethod;
    private String total; // Keeping as String based on the example JSON "1"
    private String createdAt;
    private Address billingAddress;
    private Address shippingAddress;
    private List<OrderItemResponse> orderItems;
}
