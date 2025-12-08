package org.example.POJOs.wishlist;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class AddWishlistItemRequest {
    @JsonProperty("customerId")
    private int customerId;
    @JsonProperty("productId")
    private int productId;
}
