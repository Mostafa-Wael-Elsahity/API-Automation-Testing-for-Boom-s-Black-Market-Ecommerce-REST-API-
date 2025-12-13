package org.example.POJOs.wishlist;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class AddWishlistItemRequest {
    @JsonProperty("customerId")
    private int customerId;
    @JsonProperty("productId")
    private int productId;
}
