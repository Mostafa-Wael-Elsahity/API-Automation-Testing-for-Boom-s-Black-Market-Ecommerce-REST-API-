package org.example.POJOs.signup;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Accessors(chain = true)
public class SignupUserRequest {
    private String username;
    private String password;
    private String name;
    private String email;
    private String phone;
    private String avatar;
}
