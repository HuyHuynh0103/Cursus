package com.fsa.cursus.service;

import com.fsa.cursus.model.entity.Account;
import com.fsa.cursus.model.entity.Course;
import com.fsa.cursus.model.response.CourseAccountResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

public interface AccountService {

    Account findByUsername(String username);
    Account findByEmail(String email);
    Account saveOrUpdate(Account account);
    Page<Account> getAllAccount(Pageable pageable);
    Account getAccountById(Long accountId);
    Long countAllAccount();
    void resetPassword(String email);
    Account findByResetToken(String resetToken);

    void insertCourseIntoCart(Long accountId, Long courseId);
    Course checkCourseIntoCart(Long accountId, Long courseId);

    List<Course> readAllCourseFromAccount(Long accountId);

    void deleteCourseIntoCart(Long accountId, Long courseId);
}

