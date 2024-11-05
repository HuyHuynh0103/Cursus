package org.example.frontend.model.response;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class AccountResponse implements Serializable {

    private Long accountId;
    private String email;
    private String password;
    private String fullName;
    private String username;
    private String role;
    private boolean status;
    private String avatar;
    private MultipartFile file;
    private long createdAt;
    private long updatedAt;
    private String createdAtDateTime; // dd/MM/yyyy HH:mm:ss
    private String updatedAtDateTime; // dd/MM/yyyy HH:mm:ss

}
