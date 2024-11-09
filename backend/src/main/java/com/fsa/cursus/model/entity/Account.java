package com.fsa.cursus.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Setter
@Getter
@Entity
@Table(name = "accounts")
@NoArgsConstructor
@AllArgsConstructor
public class Account implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "account_id")
    private Long accountId;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    @Size(max = 100, message = "Email must be less than 100 characters")
    @Column(name = "email", unique = true, nullable = false, length = 100)
    private String email;

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 20, message = "Username must be between 3 and 20 characters")
    @Pattern(regexp = "^[^\\s]+$", message = "Username cannot contain whitespace")
    @Column(name = "username", unique = true, nullable = false, length = 20)
    private String username;

    @NotBlank(message = "Full name is required")
    @Size(max = 50, message = "Full name must be less than 50 characters")
    @Pattern(regexp = "^[^\\s].*[^\\s]$", message = "Full name cannot start or end with whitespace")
    @Column(name = "full_name", nullable = false, length = 50)
    private String fullName;

    @Size(min = 8, max = 100, message = "Password must be at least 8 characters and less than 100 characters")
    @Pattern(regexp = "^[^\\s]+$", message = "Password cannot contain whitespace")
    @Column(name = "password", nullable = false, length = 100)
    private String password;

    @NotBlank(message = "Role is required")
    @Pattern(regexp = "^[A-Za-z]+$", message = "Role should only contain alphabetic characters")
    @Column(name = "role", nullable = false, length = 30)
    private String role;

    @NotNull(message = "Status is required")
    @Column(name = "status", nullable = false)
    private boolean status = true;

    @Size(max = 255, message = "Avatar URL must be less than 255 characters")
    @Column(name = "avatar")
    private String avatar;

    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private Set<Feedback> feedbacks = new HashSet<>();

    @Size(max = 255, message = "Reset token must be less than 255 characters")
    @Column(name = "reset_token", unique = true)
    private String resetToken;

    @Column(name = "reset_token_expiration")
    private Long resetTokenExpiration;

    @Column(name = "created_at", nullable = false, updatable = false)
    private long createdAt = System.currentTimeMillis();

    @Column(name = "updated_at", nullable = false)
    private long updatedAt = System.currentTimeMillis();

    @ManyToMany(mappedBy = "accountSet")
    private Set<Course> courseSet = new HashSet<>();

    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private Set<Cart> cartSet = new HashSet<>();

    @OneToMany(mappedBy = "account")
    private Set<CartDetail> cartDetailSet = new HashSet<>();

    public Account(Long accountId) {
        this.accountId = accountId;
    }
}
