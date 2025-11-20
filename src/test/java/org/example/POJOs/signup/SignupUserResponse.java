package org.example.POJOs.signup;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.example.POJOs.customer.Customer;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SignupUserResponse {
    @JsonProperty("customer")
    private Customer customer;
}
