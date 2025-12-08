package org.example.POJOs.address;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Accessors(chain = true)
public class AddressRequest {
    private Address billingAddress;
    private Address shippingAddress;
}
