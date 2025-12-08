package org.example.POJOs.wishlist;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
public class UpdateWishlistRequest {

    @JsonProperty("productId")
    private int productId;

    @JsonProperty("customerId")
    private int customerId;
}
