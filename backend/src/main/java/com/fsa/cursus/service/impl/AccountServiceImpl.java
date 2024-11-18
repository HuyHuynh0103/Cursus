package com.fsa.cursus.service.impl;

import com.fsa.cursus.handle.MailHandler;
import com.fsa.cursus.model.entity.Account;
import com.fsa.cursus.model.entity.Course;
import com.fsa.cursus.model.request.CourseAccountRequest;
import com.fsa.cursus.repository.AccountRepository;
import com.fsa.cursus.repository.CourseRepository;
import com.fsa.cursus.service.AccountService;
import com.fsa.cursus.service.FileService;
import com.fsa.cursus.service.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AccountServiceImpl implements AccountService {

    @Autowired
    private final AccountRepository accountRepository;
    private final MailHandler mailHandler;

    @Autowired
    @Qualifier("cloudFileService")
    private FileService fileService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private CourseRepository courseRepository;

    public AccountServiceImpl(AccountRepository accountRepository, MailHandler mailHandler) {
        this.accountRepository = accountRepository;
        this.mailHandler = mailHandler;
    }

    @Override
    public Account findByUsername(String username) {
        return accountRepository.findByUsername(username).orElse(null);
    }

    @Override
    public Account findByEmail(String email) {
        return accountRepository.findByEmail(email).orElse(null);
    }

    @Override
    public Account saveOrUpdate(Account account) {
        Account existingAccount = accountRepository.findById(account.getAccountId()).orElse(null);
        if (existingAccount != null && !existingAccount.isStatus()) {
            tokenService.deleteTokensByUsername(existingAccount.getUsername());
        }
        return accountRepository.save(account);
    }

    @Override
    public Page<Account> getAllAccount(Pageable pageable) {
        Pageable sortedByUpdatedAt = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("updatedAt").descending());
        return accountRepository.findAll(sortedByUpdatedAt);
    }

    @Override
    public Account getAccountById(Long accountId) {
        return accountRepository.findById(accountId).orElse(null);
    }

    @Override
    public Long countAllAccount() {
        return accountRepository.count();
    }

    @Override
    public void resetPassword(String email) {
        Account account = accountRepository.findByEmail(email).orElse(null);
        if (account != null) {
            String token = UUID.randomUUID().toString();
            account.setResetToken(token);
            accountRepository.save(account);

            String resetLink = "http://localhost:8888/account/reset-password?token=" + token;
            String emailBody = "<p>You requested to reset your password.</p>" + "<p>Click the link below to reset your password:</p>" + "<a href=\"" + resetLink + "\">Reset Password</a>";

            mailHandler.sendEmail(email, "Password Reset Request", emailBody);
        }
    }

    @Override
    public Account findByResetToken(String resetToken) {
        return accountRepository.findByResetToken(resetToken).orElse(null);
    }

    @Override
    public String insertCourseIntoCart(Long accountId, Long courseId) {
        Optional<Course> course = courseRepository.findById(courseId);
        Optional<Account> account = accountRepository.findById(accountId);

        StringBuilder result = new StringBuilder();

        // Success
        if (course.isPresent() && account.isPresent()) {
          accountRepository.insertCourseIntoCart(accountId, courseId);
          result.append("Add course to cart successful");
        } else {

          // Error
          if (course.isEmpty()) {
            result.append("Course not found");
          }

          if (account.isEmpty()) {
            if (result.isEmpty()) {
              result.append("Account not found");
            } else {
              result.append(", ").append("Account not found");
            }
          }
        }

        return result.toString();
    }

    @Override
    public Course checkCourseIntoCart(Long accountId, Long courseId) {
        return accountRepository.checkCourseIntoCart(accountId, courseId);
    }

    @Override
    public List<Course> readAllCourseFromAccount(Long accountId) {
        return accountRepository.readAllCourseFromAccount(accountId);
    }

    @Override
    @Transactional
    public void deleteCourseIntoCart(Long accountId, Long courseId) {
        Optional<Account> account = accountRepository.findById(accountId);

        if (account.isPresent()) {
            accountRepository.deleteCourseAccount(accountId, courseId);
        }
    }
}