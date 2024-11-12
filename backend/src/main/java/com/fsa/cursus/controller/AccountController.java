package com.fsa.cursus.controller;

import com.fsa.cursus.model.entity.Account;
import com.fsa.cursus.model.mapper.AccountMapper;
import com.fsa.cursus.model.response.ApiResponse;
import com.fsa.cursus.service.AccountService;
import com.fsa.cursus.service.FileService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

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
    public ResponseEntity<ApiResponse> updateAccount(@PathVariable Long accountId, @RequestPart("account") @Valid Account account, BindingResult bindingResult, @RequestPart(value = "file", required = false) MultipartFile file) {

        Map<String, String> errors = new HashMap<>();

        // Kiểm tra nếu có lỗi validate
        if (bindingResult.hasErrors()) {
            bindingResult.getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        }

        // Kiểm tra các lỗi tùy chỉnh với email và username trùng lặp
        Account existingAccount = accountService.getAccountById(accountId);
        if (existingAccount == null) {
            errors.put("account", "Account not found");
        }

        if (accountService.findByUsername(account.getUsername()) != null && !existingAccount.getUsername().equals(account.getUsername())) {
            errors.put("username", "Username already exists");
        }
        if (accountService.findByEmail(account.getEmail()) != null && !existingAccount.getEmail().equals(account.getEmail())) {
            errors.put("email", "Email already exists");
        }

        // Nếu có lỗi, trả về lỗi dưới dạng response
        if (!errors.isEmpty()) {
            ApiResponse response = createApiResponse("Validation errors", null);
            response.setMetadata(errors);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Cập nhật các thuộc tính của account hiện có với giá trị mới
        existingAccount.setUsername(account.getUsername());
        existingAccount.setFullName(account.getFullName());
        existingAccount.setRole(account.getRole());
        existingAccount.setStatus(account.isStatus());
        existingAccount.setEmail(account.getEmail());
        existingAccount.setUpdatedAt(System.currentTimeMillis());

        // Xử lý file avatar nếu có
        if (file != null && !file.isEmpty()) {
            String fileUrl = fileService.uploadFile(file);
            if (fileUrl == null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(createApiResponse("File upload failed", null));
            }
            existingAccount.setAvatar(fileUrl);
        }

        // Lưu lại account đã được cập nhật
        Account updatedAccount = accountService.saveOrUpdate(existingAccount);
        ApiResponse response = createApiResponse("Account updated successfully", accountMapper.convertToDTO(updatedAccount));

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createAccount(@Valid @RequestPart("account") Account account, BindingResult bindingResult, @RequestPart(value = "file", required = false) MultipartFile file) {

        Map<String, String> errors = new HashMap<>();

        // Check if there are any validation errors from model annotations
        if (bindingResult.hasErrors()) {
            bindingResult.getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        }

        // Custom validations for unique fields
        if (accountService.findByUsername(account.getUsername()) != null) {
            errors.put("username", "Username already exists");
        }
        if (accountService.findByEmail(account.getEmail()) != null) {
            errors.put("email", "Email already exists");
        }

        // If there are validation errors, return them in the response
        if (!errors.isEmpty()) {
            ApiResponse response = createApiResponse("Validation errors", null);
            response.setMetadata(errors);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        // Handle file upload if provided
        if (file != null) {
            String fileUrl = fileService.uploadFile(file);
            account.setAvatar(fileUrl);
        } else {
            account.setAvatar(null);
        }

        // Encode and save account
        account.setPassword(passwordEncoder.encode(account.getPassword()));
        Account savedAccount = accountService.saveOrUpdate(account);
        return ResponseEntity.ok(createApiResponse("Account created successfully", accountMapper.convertToDTO(savedAccount)));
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
        return ResponseEntity.ok(createApiResponse("Reset password successfully", null));
    }

    private ApiResponse createApiResponse(String message, Object data) {
        ApiResponse response = new ApiResponse();
        response.ok(message, data);
        return response;
    }
}
