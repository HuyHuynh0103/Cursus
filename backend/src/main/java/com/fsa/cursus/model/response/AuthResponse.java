package com.fsa.cursus.model.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private long id;
    private String fullName;
    private String username;
    private String role;
    private String accessToken;
    private String refreshToken;
    private String avatar;
}
