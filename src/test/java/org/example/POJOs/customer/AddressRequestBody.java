package org.example.POJOs.customer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.example.POJOs.address.Address;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Accessors(chain = true)
public class AddressRequestBody {

    @JsonProperty("billingAddress")
    private Address billingAddress;

    @JsonProperty("shippingAddress")
    private Address shippingAddress;
}
