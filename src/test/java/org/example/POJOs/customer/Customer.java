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
public class Customer {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("username")
    private String username;

    @JsonProperty("email")
    private String email;

    @JsonProperty("joinDate")
    private String joinDate;

    @JsonProperty("phone")
    private String phone;

    @JsonProperty("billingAddressId")
    private Integer billingAddressId;

    @JsonProperty("shippingAddressId")
    private Integer shippingAddressId;

    @JsonProperty("avatar")
    private String avatar;

    @JsonProperty("password")
    private String password;

    @JsonProperty("billingAddress")
    private Address billingAddress;

    @JsonProperty("shippingAddress")
    private Address shippingAddress;

}