package org.example.POJOs.wishlist;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class UpdateWishlistRequest {

    @JsonProperty("productId")
    private int productId;

    @JsonProperty("customerId")
    private int customerId;
}
