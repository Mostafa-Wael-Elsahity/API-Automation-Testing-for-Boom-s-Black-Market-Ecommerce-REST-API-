package org.example.POJOs.review;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class CustomerDetails {
    private String username;
    private String avatar;
}
