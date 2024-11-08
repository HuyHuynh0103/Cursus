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
public class AccountRequest implements Serializable {
    private Long accountId;
    private String username;
    private String email;
    private String password;
    private String fullName;
    private Boolean status;
    private String role;
    private String avatar;
    private long createdAt;
    private long updatedAt;
    private String createdAtDateTime;
    private String updatedAtDateTime;

    @JsonIgnore
    private MultipartFile file;
}