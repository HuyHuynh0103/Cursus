package com.fsa.cursus.model.mapper;

import com.fsa.cursus.model.entity.Account;
import com.fsa.cursus.model.response.AccountResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class AccountMapper {

    public AccountResponse convertToDTO(Account account) {
        if (account == null) {
            return null;
        }

        // Create DTO without exposing the password
        AccountResponse accountResponse = new AccountResponse();
        accountResponse.setAccountId(account.getAccountId());
        accountResponse.setFullName(account.getFullName());
//        accountResponse.setPassword(account.getPassword()); // Avoid exposing password
        accountResponse.setRole(account.getRole());
        accountResponse.setStatus(account.isStatus());
        accountResponse.setUsername(account.getUsername());
        accountResponse.setEmail(account.getEmail());
        accountResponse.setAvatar(account.getAvatar());
        accountResponse.setCreatedAt(account.getCreatedAt());
        accountResponse.setUpdatedAt(account.getUpdatedAt());

        return accountResponse;
    }

    public List<AccountResponse> convertToDTO(List<Account> accountList) {
        if (accountList == null) {
            return new ArrayList<>(); // Return an empty list instead of null
        }

        List<AccountResponse> accountResponseList = new ArrayList<>();
        for (Account account : accountList) {
            AccountResponse accountResponse = convertToDTO(account);
            if (accountResponse != null) {
                accountResponseList.add(accountResponse);
            }
        }
        return accountResponseList;
    }
}
