package com.fsa.cursus.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "FullName is required.")
    private String fullName;

    @NotBlank(message = "Username is required.")
    private String username;

    @NotBlank(message = "Password is required.")
    private String password;

    @NotBlank(message = "Role is required.")
    private String role;

    @NotBlank(message = "Email is required.")
    private String email;

    private boolean status;

    private long createdAt = System.currentTimeMillis();

    private long updatedAt = System.currentTimeMillis();
}
