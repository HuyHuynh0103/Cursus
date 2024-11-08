package com.fsa.cursus.controller;

import com.fsa.cursus.model.entity.Account;
import com.fsa.cursus.model.entity.Course;
import com.fsa.cursus.model.mapper.AccountMapper;
import com.fsa.cursus.model.response.ApiResponse;
import com.fsa.cursus.model.response.CourseAccountResponse;
import com.fsa.cursus.service.AccountService;
import com.fsa.cursus.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/cart")
public class CartController {

  /*
  *
  * Injections
  *
  * */
  @Autowired
  private AccountService accountService;

  @Autowired
  private AccountMapper accountMapper;

  @Autowired
  private PasswordEncoder passwordEncoder;

  @Autowired
  private FileService fileService;

  /*
  *
  * API methods
  *
  * */
  @GetMapping("/add-to-cart")
  public ResponseEntity<ApiResponse> insertCourseIntoCart(@RequestParam Long accountId, @RequestParam Long courseId) {
    accountService.insertCourseIntoCart(accountId, courseId);
    return ResponseEntity.ok(createApiResponse("Add course successfully", null));
  }

  @GetMapping("/check-cart")
  public ResponseEntity<ApiResponse> getCourseIntoCart(@RequestParam Long accountId, @RequestParam Long courseId) {
    ApiResponse apiResponse = new ApiResponse();

    Course ca = accountService.checkCourseIntoCart(accountId, courseId);

    if (ca != null) {
      // from chatGPT
      Optional<Account> accountOptional = ca.getAccountSet().stream().filter(account -> account.getAccountId().equals(accountId)).findFirst();

      CourseAccountResponse csa = new CourseAccountResponse();
      if (accountOptional.isPresent()) {
        csa.setAccountId(accountOptional.get().getAccountId());
      }
      csa.setCourseId(ca.getCourseId());

      apiResponse.ok(csa);
    } else {
      apiResponse.ok("Not found", HttpStatus.OK);
      return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    return new ResponseEntity<>(apiResponse, HttpStatus.OK);
  }

  /*
  *
  * Other sub funcs
  *
  * */
  private ApiResponse createApiResponse(String message, Object data) {
    ApiResponse response = new ApiResponse();
    response.ok(message, data);
    return response;
  }
}
