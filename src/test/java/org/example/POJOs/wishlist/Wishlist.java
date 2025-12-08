package org.example.POJOs.wishlist;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Wishlist {
    private int id;
    private String name;
    private String username;
    private List<WishlistItem> wishlistItems;
}
