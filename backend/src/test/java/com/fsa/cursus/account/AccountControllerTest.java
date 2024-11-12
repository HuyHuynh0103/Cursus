package com.fsa.cursus.account;

import com.fsa.cursus.controller.AccountController;
import com.fsa.cursus.model.entity.Account;
import com.fsa.cursus.model.mapper.AccountMapper;
import com.fsa.cursus.model.response.AccountResponse;
import com.fsa.cursus.model.response.ApiResponse;
import com.fsa.cursus.service.AccountService;
import com.fsa.cursus.service.FileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AccountControllerTest {

    @Mock
    private AccountService accountService;

    @Mock
    private AccountMapper accountMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private FileService fileService;

    @InjectMocks
    private AccountController accountController;

    @BeforeEach
    public void setUp() {
        // Initialize any additional setup if needed.
    }

    @Test
    public void testGetAllAccount() {
        Pageable pageable = PageRequest.of(0, 10);
        Account account = new Account();
        Page<Account> accountPage = new PageImpl<>(Collections.singletonList(account));
        when(accountService.getAllAccount(pageable)).thenReturn(accountPage);
        when(accountMapper.convertToDTO(anyList())).thenReturn(Collections.singletonList(new AccountResponse()));

        ResponseEntity<ApiResponse> response = accountController.getAllAccount(1, 10);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(accountService, times(1)).getAllAccount(pageable);
    }

    @Test
    public void testGetByAccount() {
        Account account = new Account();
        when(accountService.getAccountById(anyLong())).thenReturn(account);
        when(accountMapper.convertToDTO(any(Account.class))).thenReturn(new AccountResponse());

        ResponseEntity<ApiResponse> response = accountController.getByAccount(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(accountService, times(1)).getAccountById(1L);
    }

    @Test
    public void testCreateAccount_NoErrors() {
        Account account = new Account();
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.hasErrors()).thenReturn(false);
        when(accountService.findByUsername(anyString())).thenReturn(null);
        when(accountService.findByEmail(anyString())).thenReturn(null);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(accountService.saveOrUpdate(any(Account.class))).thenReturn(account);
        when(accountMapper.convertToDTO(any(Account.class))).thenReturn(new AccountResponse());

        ResponseEntity<ApiResponse> response = accountController.createAccount(account, bindingResult, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(accountService, times(1)).saveOrUpdate(any(Account.class));
    }

    @Test
    public void testCreateAccount_WithValidationErrors() {
        Account account = new Account();
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.hasErrors()).thenReturn(true);

        // Create a mock FieldError
        FieldError fieldError = new FieldError("account", "username", "Username is required");
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        ResponseEntity<ApiResponse> response = accountController.createAccount(account, bindingResult, null);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody().getMetadata());
        verify(accountService, times(0)).saveOrUpdate(any(Account.class));
    }

    @Test
    public void testUpdateAccount() {
        Account account = new Account();
        account.setUsername("newUsername");
        account.setEmail("newEmail@example.com");
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.hasErrors()).thenReturn(false);
        when(accountService.getAccountById(anyLong())).thenReturn(account);
        when(accountService.findByUsername(anyString())).thenReturn(null);
        when(accountService.findByEmail(anyString())).thenReturn(null);
        when(accountService.saveOrUpdate(any(Account.class))).thenReturn(account);
        when(accountMapper.convertToDTO(any(Account.class))).thenReturn(new AccountResponse());

        ResponseEntity<ApiResponse> response = accountController.updateAccount(1L, account, bindingResult, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(accountService, times(1)).saveOrUpdate(any(Account.class));
    }
}
