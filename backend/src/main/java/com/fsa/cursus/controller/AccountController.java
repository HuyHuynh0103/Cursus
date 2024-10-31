package com.fsa.cursus.controller;

import com.fsa.cursus.model.entity.Account;
import com.fsa.cursus.model.mapper.AccountMapper;
import com.fsa.cursus.model.response.ApiResponse;
import com.fsa.cursus.service.AccountService;
import com.fsa.cursus.service.FileService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;
    private final AccountMapper accountMapper;
    private final PasswordEncoder passwordEncoder;
    private final FileService fileService;

    public AccountController(AccountService accountService, AccountMapper accountMapper, PasswordEncoder passwordEncoder, FileService fileService) {
        this.accountService = accountService;
        this.accountMapper = accountMapper;
        this.passwordEncoder = passwordEncoder;
        this.fileService = fileService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getAllAccount(@RequestParam(defaultValue = "1") Integer currentPage, @RequestParam(defaultValue = "10") Integer size) {

        Pageable pageable = PageRequest.of(currentPage - 1, size);
        Page<Account> accountPage = accountService.getAllAccount(pageable);

        ApiResponse response = createApiResponse("OK", accountMapper.convertToDTO(accountPage.getContent()));
        response.setPaginationMetadata(accountPage.getTotalElements(), accountPage.getTotalPages(), accountPage.getNumber(), accountPage.getSize());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/id/{accountId}")
    public ResponseEntity<ApiResponse> getByAccount(@PathVariable Long accountId) {
        Account account = accountService.getAccountById(accountId);
        if (account == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(createApiResponse("Account not found", null));
        }

        ApiResponse response = createApiResponse("OK", accountMapper.convertToDTO(account));
        return ResponseEntity.ok(response);
    }

    @PutMapping("/id/{accountId}")
    public ResponseEntity<ApiResponse> updateAccount(@PathVariable Long accountId,
                                                     @RequestPart("account") Account account,
                                                     @RequestPart(value = "file", required = false) MultipartFile file) {
        Account existingAccount = accountService.getAccountById(accountId);
        if (existingAccount == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(createApiResponse("Account not found", null));
        }

        // Update the fields of the existing account with new values
        existingAccount.setUsername(account.getUsername());
        existingAccount.setFullName(account.getFullName());
        existingAccount.setRole(account.getRole());
        existingAccount.setStatus(account.isStatus());
        existingAccount.setEmail(account.getEmail());

        // Check if the file is provided for the avatar
        if (file != null && !file.isEmpty()) {
            // Upload the file and get the URL
            String fileUrl = fileService.uploadFile(file);
            if (fileUrl == null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(createApiResponse("File upload failed", null));
            }
            // Set the new avatar URL
            existingAccount.setAvatar(fileUrl);
        }

        Account updatedAccount = accountService.saveOrUpdate(existingAccount);
        ApiResponse response = createApiResponse("Account updated successfully", accountMapper.convertToDTO(updatedAccount));

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createAccount(@RequestPart("account") Account account, @RequestPart(value = "file", required = false) MultipartFile file) {
        if (accountService.findByUsername(account.getUsername()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(createApiResponse("Username already exists", null));
        }
        if (accountService.findByEmail(account.getEmail()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(createApiResponse("Email already exists", null));
        }

        // Check if the file is provided
        if (file != null && !file.isEmpty()) {
            // Upload the file and get the URL
            String fileUrl = fileService.uploadFile(file);
            if (fileUrl == null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(createApiResponse("File upload failed", null));
            }
            // Set the file URL to the account
            account.setAvatar(fileUrl);
        } else {
            // Set the avatar to null or a default image URL if no file is uploaded
            account.setAvatar(null); // or you can set it to a default URL
        }

        account.setPassword(passwordEncoder.encode(account.getPassword()));
        Account savedAccount = accountService.saveOrUpdate(account);

        ApiResponse response = createApiResponse("Account created successfully", accountMapper.convertToDTO(savedAccount));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/count")
    public ResponseEntity<ApiResponse> countAllAccount() {
        Long count = accountService.countAllAccount();
        ApiResponse response = createApiResponse("Total accounts count", count);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/request-reset-password")
    public ResponseEntity<ApiResponse> requestResetPassword(@RequestParam String email) {
        accountService.resetPassword(email);
        return ResponseEntity.ok(createApiResponse("Password reset link sent successfully", null));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse> resetPassword(@RequestParam String token, @RequestParam String newPassword) {
        Account account = accountService.findByResetToken(token);
        if (account == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(createApiResponse("Invalid token", null));
        }
        account.setPassword(passwordEncoder.encode(newPassword));  // Hash the new password
        account.setResetToken(null);                               // Clear the reset token after use
        accountService.saveOrUpdate(account);
        return ResponseEntity.ok(createApiResponse("Password reset successfully", null));
    }

    private ApiResponse createApiResponse(String message, Object data) {
        ApiResponse response = new ApiResponse();
        response.ok(message, data);
        return response;
    }
}
