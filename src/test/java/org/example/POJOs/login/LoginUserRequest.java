package org.example.POJOs.login;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Accessors(chain = true)
public class LoginUserRequest {
    @JsonProperty("username")
    private String username;
    @JsonProperty("password")
    private String password;
}
