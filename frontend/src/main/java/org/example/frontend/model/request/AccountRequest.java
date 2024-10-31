package org.example.frontend.model.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountRequest implements Serializable {

    private Long accountId;

    @NotBlank(message = "Username is required.")
    private String username;

    @Email(message = "Email should be valid.")
    @NotBlank(message = "Email is required.")
    private String email;

    @NotBlank(message = "Password is required.")
    private String password;

    @NotBlank(message = "Full name is required.")
    private String fullName;

    @NotNull(message = "Status is required.")
    private Boolean status;

    @NotBlank(message = "Role is required.")
    private String role;

    @NotBlank(message = "Avatar is required.")
    private String avatar;

    @JsonIgnore
    private MultipartFile file;
}