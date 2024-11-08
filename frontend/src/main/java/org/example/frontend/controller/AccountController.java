package org.example.frontend.controller;

import jakarta.servlet.http.HttpSession;
import org.example.frontend.model.request.AccountRequest;
import org.example.frontend.model.response.AccountResponse;
import org.example.frontend.model.response.ApiResponse;
import org.example.frontend.model.response.AuthResponse;
import org.example.frontend.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping(value = "/account")
public class AccountController {
    @Autowired
    private AccountService accountService;

    @GetMapping("/list")
    public String getAllAccounts(Model model, @RequestParam(required = false, defaultValue = "1") Integer currentPage, @RequestParam(required = false, defaultValue = "5") Integer size, HttpSession session, @RequestParam(required = false) String msg) {
        try {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            // Retrieve accounts and other necessary attributes
            ApiResponse<List<AccountResponse>> apiResponse = accountService.getAllAccounts(currentPage, size, userLogin.getAccessToken());

            List<AccountResponse> accountList = apiResponse.getPayload();
            Map<String, Object> metadata = apiResponse.getMetadata();

            // Set attributes for the view
            model.addAttribute("accountList", accountList);
            model.addAttribute("totalPages", metadata.get("totalPages"));
            model.addAttribute("totalElements", metadata.get("totalElements"));
            model.addAttribute("currentPage", currentPage);
            model.addAttribute("size", size);

            // Check for the "msg" parameter and add an appropriate message to the model
            if ("account-add-success".equals(msg)) {
                model.addAttribute("successMessage", "Account successfully created!");
            } else if ("account-update-success".equals(msg)) {
                model.addAttribute("successMessage", "Account successfully updated!");
            }

            return "account-list";
        } catch (Exception ex) {
            ex.printStackTrace();
            return "error";
        }
    }

    @PostMapping("/save")
    public String addAccount(
            @ModelAttribute AccountRequest account,
            @RequestParam(value = "file", required = false) MultipartFile file,
            HttpSession session,
            Model model) {

        AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
        if (userLogin == null) {
            return "redirect:/login";
        }

        // Attach file to the account request
        account.setFile(file);

        // Call backend service method to add account
        ApiResponse apiResponse = accountService.addAccount(account, userLogin.getAccessToken());

        if (apiResponse != null && "SUCCESS".equals(apiResponse.getStatus()) && apiResponse.getMetadata() == null) {
            // Redirect to account list with success message if the account was created successfully
            return "redirect:/account/list?msg=account-add-success";
        } else if (apiResponse != null) {
            // Handle field errors returned in the metadata
            Map<String, String> errors = apiResponse.getMetadata();
            if (errors != null) {
                model.addAttribute("usernameError", errors.get("username"));
                model.addAttribute("emailError", errors.get("email"));
                model.addAttribute("fullNameError", errors.get("fullName"));
                model.addAttribute("passwordError", errors.get("password"));
                model.addAttribute("roleError", errors.get("role"));
            }

            // Add the account and isUpdate attributes to the model
            model.addAttribute("account", account);
            model.addAttribute("isUpdate", false);
            return "account-update";
        } else {
            // If API response is null or unsuccessful, return to the form with error messages
            model.addAttribute("account", account);
            model.addAttribute("isUpdate", false);
            model.addAttribute("errorMessage", "An unexpected error occurred. Please try again.");
            return "account-update";
        }
    }

    @GetMapping("/add")
    public String addAccount(Model model) {
        model.addAttribute("account", new AccountResponse());
        model.addAttribute("isUpdate", false);
        return "account-update"; // Shared view for both add and update
    }

    @GetMapping("/update/{accountId}")
    public String updateAccount(@PathVariable Long accountId, Model model, HttpSession session) {
        try {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            // Fetch the account details first
            ApiResponse<AccountResponse> apiResponse = accountService.getAccountById(accountId, userLogin.getAccessToken());
            if (apiResponse != null) {
                AccountResponse account = apiResponse.getPayload(); // Get the account from the response

                if (account != null) {
                    // Convert createdAt timestamp to LocalDateTime and format it
                    Long createdAtTimestamp = account.getCreatedAt();
                    LocalDateTime createdAt = LocalDateTime.ofInstant(Instant.ofEpochMilli(createdAtTimestamp), ZoneId.systemDefault());
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
                    account.setCreatedAtDateTime(createdAt.format(formatter)); // Set formatted string

                    // Convert updatedAt timestamp to LocalDateTime and format it
                    Long updatedAtTimestamp = account.getUpdatedAt();
                    LocalDateTime updatedAt = LocalDateTime.ofInstant(Instant.ofEpochMilli(updatedAtTimestamp), ZoneId.systemDefault());
                    account.setUpdatedAtDateTime(updatedAt.format(formatter)); // Set formatted string

                    model.addAttribute("account", account);
                    model.addAttribute("isUpdate", true);
                    return "account-update"; // Shared view for both add and update
                }
            }

            return "error"; // Return error view if fetching account data fails
        } catch (Exception ex) {
            ex.printStackTrace();
            return "error";
        }
    }

    @PostMapping("/update/{accountId}")
    public String updateAccount(
            @PathVariable Long accountId,
            @ModelAttribute AccountRequest account,
            @RequestParam(value = "file", required = false) MultipartFile file,
            Model model,
            HttpSession session) {

        // Check if the user is not logged in
        AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
        if (userLogin == null) {
            return "redirect:/login";
        }

        // Set accountId for the account
        account.setAccountId(accountId);

        // If there is a file, set the file for the account
        if (file != null && !file.isEmpty()) {
            account.setFile(file); // Set the file for uploading
        }

        // Call the updateAccount method from the service
        ApiResponse apiResponse = accountService.updateAccount(account, userLogin.getAccessToken());

        // Check if the API response is successful and has no errors
        if (apiResponse != null && "SUCCESS".equals(apiResponse.getStatus()) && apiResponse.getMetadata() == null) {
            return "redirect:/account/list?msg=account-update-success";
        } else if (apiResponse != null) {
            // Handle errors if present in the metadata from the API
            Map<String, String> errors = apiResponse.getMetadata();

            if (errors != null) {
                // Set error messages to the model
                model.addAttribute("usernameError", errors.get("username"));
                model.addAttribute("emailError", errors.get("email"));
                model.addAttribute("fullNameError", errors.get("fullName"));
                model.addAttribute("passwordError", errors.get("password"));
                model.addAttribute("roleError", errors.get("role"));
            }

            // Ensure the account's timestamp fields are formatted correctly before returning it to the view
            if (account != null) {
                Long createdAtTimestamp = account.getCreatedAt();
                if (createdAtTimestamp != null) {
                    LocalDateTime createdAt = LocalDateTime.ofInstant(Instant.ofEpochMilli(createdAtTimestamp), ZoneId.systemDefault());
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
                    account.setCreatedAtDateTime(createdAt.format(formatter)); // Set formatted string
                }

                Long updatedAtTimestamp = account.getUpdatedAt();
                if (updatedAtTimestamp != null) {
                    LocalDateTime updatedAt = LocalDateTime.ofInstant(Instant.ofEpochMilli(updatedAtTimestamp), ZoneId.systemDefault());
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
                    account.setUpdatedAtDateTime(updatedAt.format(formatter)); // Set formatted string
                }
            }

            // Add information to the model to display the form with errors
            model.addAttribute("account", account);  // Add the original account object back with error messages
            model.addAttribute("isUpdate", true);    // Indicate that this is an update action
            return "account-update";  // Return the update form view
        } else {
            // If the API does not return a response or has an unknown error
            model.addAttribute("account", account);
            model.addAttribute("isUpdate", true);
            model.addAttribute("errorMessage", "An unexpected error occurred. Please try again.");
            return "account-update";
        }
    }

    @GetMapping("/detail/{accountId}")
    public String detailAccount(@PathVariable Long accountId, Model model, HttpSession session) {
        try {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            ApiResponse<AccountResponse> apiResponse = accountService.getAccountById(accountId, userLogin.getAccessToken());
            if (apiResponse != null) {
                AccountResponse account = apiResponse.getPayload();

                if (account != null) {
                    Long createdAtTimestamp = account.getCreatedAt();
                    LocalDateTime createdAt = LocalDateTime.ofInstant(Instant.ofEpochMilli(createdAtTimestamp), ZoneId.systemDefault());
                    // Format LocalDateTime to String
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
                    account.setCreatedAtDateTime(createdAt.format(formatter)); // Set formatted string

                    Long updatedAtTimestamp = account.getUpdatedAt();
                    LocalDateTime updatedAt = LocalDateTime.ofInstant(Instant.ofEpochMilli(updatedAtTimestamp), ZoneId.systemDefault());
                    // Format LocalDateTime to String
                    account.setUpdatedAtDateTime(updatedAt.format(formatter)); // Set formatted string
                }

                model.addAttribute("account", account);
                return "account-detail";
            }

            return "error";
        } catch (Exception ex) {
            ex.printStackTrace();
            return "error";
        }
    }

    @GetMapping("/reset-password")
    public String resetPasswordForm(@RequestParam(required = false) String token, Model model) {
        if (token != null && !token.isEmpty()) {
            model.addAttribute("token", token);
            return "new-password"; // Return view for entering new password
        }
        return "reset-password"; // Return to reset-password view if no token is present
    }

    @PostMapping("/request-reset-password")
    public String requestResetPassword(@RequestParam String email, Model model) {
        try {
            ApiResponse apiResponse = accountService.requestResetPassword(email);
            if (apiResponse != null && apiResponse.getStatus().equals("SUCCESS")) {
                model.addAttribute("success", "Reset password link has been sent to your email.");
                return "reset-password"; // Return to reset-password view with success message
            }
            model.addAttribute("error", "Failed to send reset password link.");
            return "reset-password"; // Return to reset-password view with error message
        } catch (Exception ex) {
            ex.printStackTrace();
            model.addAttribute("error", "An error occurred while sending reset password link.");
            return "reset-password"; // Return to reset-password view with error message
        }
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String token, @RequestParam String newPassword, Model model) {
        try {
            ApiResponse apiResponse = accountService.resetPassword(token, newPassword);
            if (apiResponse != null && apiResponse.getStatus().equals("SUCCESS")) {
                model.addAttribute("success", "Password reset successfully.");
                return "new-password"; // Return to reset-password view with success message
            }
            model.addAttribute("error", "Failed to reset password.");
            return "new-password"; // Return to reset-password view with error message
        } catch (Exception ex) {
            ex.printStackTrace();
            model.addAttribute("error", "An error occurred while resetting password.");
            return "new-password"; // Return to reset-password view with error message
        }
    }
}
