package com.fsa.cursus.controller;

import com.fsa.cursus.model.entity.*;
import com.fsa.cursus.model.mapper.AccountMapper;
import com.fsa.cursus.model.request.CartDetailRequest;
import com.fsa.cursus.model.request.CourseAccountRequest;
import com.fsa.cursus.model.response.*;
import com.fsa.cursus.repository.AccountRepository;
import com.fsa.cursus.repository.CartRepository;
import com.fsa.cursus.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.*;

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

  @Autowired
  private AccountRepository accountRepository;

  @Autowired
  private CourseService courseService;

  @Autowired
  private CartService cartService;

  @Autowired
  private CartDetailService cartDetailService;

  /*
   *
   * API methods
   *
   * */
  @PostMapping("/add-to-cart")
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

  @GetMapping("/get-all-in-cart")
  public ResponseEntity<ApiResponse> getAllInCart(@RequestParam Long accountId) {
    ApiResponse apiResponse = new ApiResponse();
    List<Course> cList = accountService.readAllCourseFromAccount(accountId);

    List<CourseResponse> csaList = new ArrayList<>();

    if (!cList.isEmpty()) {
      for (Course c : cList) {
        CourseResponse csaTemp = new CourseResponse();

        // adding information of coding
        csaTemp.setCourseId(c.getCourseId());
        csaTemp.setName(c.getName());
        csaTemp.setDescription(c.getDescription());
        csaTemp.setImage(c.getImage());
        csaTemp.setSummary(c.getSummary());
        csaTemp.setTotalDuration(c.getTotalDuration());
        csaTemp.setPrice(c.getPrice());

        // adding account
        Account account = c.getAccount();
        if (account != null) {
          AccountResponse accountResponse = new AccountResponse();
          accountResponse.setAccountId(account.getAccountId());
          accountResponse.setFullName(account.getFullName());
          csaTemp.setAccount(accountResponse);
        }

        // adding categories set
        Set<Category> categories = c.getCategorySet();
        Set<CategoryResponse> categoriesResponse = new HashSet<>();
        for (Category category : categories) {
          CategoryResponse categoryResponse = new CategoryResponse();
          categoryResponse.setCategoryId(category.getCategoryId());
          categoryResponse.setCategoryName(category.getCategoryName());

          categoriesResponse.add(categoryResponse);
        }
        csaTemp.setCategories(categoriesResponse);

        // save all category into course.
        csaList.add(csaTemp);
      }
    }

    apiResponse.ok(csaList);
    return new ResponseEntity<>(apiResponse, HttpStatus.OK);
  }

  @PostMapping("/delete-course-in-cart")
  public ResponseEntity<ApiResponse> deleteCourseFromCart(@RequestParam Long accountId, @RequestParam Long courseId) {
    ApiResponse apiResponse = new ApiResponse();

    accountService.deleteCourseIntoCart(accountId, courseId);
    apiResponse.ok("The course was deleted", HttpStatus.OK);

    return new ResponseEntity<>(apiResponse, HttpStatus.OK);
  }

  @PostMapping("/save-cart")
  public ResponseEntity<CartSavedResponse> saveCart(@RequestBody Cart cart) {
    Cart cartSaved = cartService.saveCart(cart);

    CartSavedResponse cartSavedResponse = new CartSavedResponse();
    cartSavedResponse.setAccountId(cartSaved.getAccount().getAccountId());
    cartSavedResponse.setCartId(cartSaved.getCartId());
    cartSavedResponse.setTotalItem(cartSaved.getTotalItem());
    cartSavedResponse.setTotalPrice(cartSaved.getTotalPrice());
    cartSavedResponse.setCreatedAt(cartSaved.getCreatedAt());

    return new ResponseEntity<>(cartSavedResponse, HttpStatus.OK);  
  }

  @PostMapping("/save-cart-detail/{accountId}/{cartId}")
  public ResponseEntity<ApiResponse> saveCartDetail(
    @PathVariable("accountId") Long accountId,
    @PathVariable("cartId") Long cartId,
    @RequestBody List<CartDetailRequest> cartDetailRequestList
  ) {
    ApiResponse apiResponse = new ApiResponse();
    List<CartDetailResponse> cartDetailList = cartDetailService.saveCartDetail(accountId, cartId, cartDetailRequestList);
    apiResponse.ok(cartDetailList);
    return new ResponseEntity<>(apiResponse, HttpStatus.OK);
  }

  @GetMapping("/get-my-courses/{accountId}")
  public ResponseEntity<ApiResponse> getMyCourse(@PathVariable("accountId") Long accountId) {
    ApiResponse apiResponse = new ApiResponse();
    List<CourseResponse> rsList = cartDetailService.getAllCourseFromAccount(accountId);
    apiResponse.ok(rsList);
    return new ResponseEntity<>(apiResponse, HttpStatus.OK);
  }

  @GetMapping("/get-all-cart/{accountId}")
  public ResponseEntity<ApiResponse> getAllCartFromAccount(@PathVariable("accountId") Long accountId) {
    ApiResponse apiResponse = new ApiResponse();
    List<CartSavedResponse> rsList = cartService.getAllCartFromAccount(accountId);
    apiResponse.ok(rsList);
    return new ResponseEntity<>(apiResponse, HttpStatus.OK);
  }

  @DeleteMapping("/delete-cart/{accountId}")
  public ResponseEntity<ApiResponse> deleteCartFromAccount(@PathVariable("accountId") Long accountId) {
    ApiResponse apiResponse = new ApiResponse();
    cartService.deleteCartFromAccount(accountId);
    return new ResponseEntity<>(apiResponse, HttpStatus.OK);
  }

  @GetMapping("/check-course-has-bought")
  public ResponseEntity<ApiResponse> checkCourseHasBought(@RequestParam Long accountId, @RequestParam Long courseId) {
    ApiResponse apiResponse = new ApiResponse();
    boolean isBought = cartService.checkCourseHasBought(accountId, courseId);
    apiResponse.ok(isBought);
    return new ResponseEntity<>(apiResponse, HttpStatus.OK);
  }

  @PostMapping("/purchase-cart/{accountId}")
  public ResponseEntity<ApiResponse> purchaseCart(@PathVariable("accountId") Long accountId) {
    ApiResponse apiResponse = new ApiResponse();
    PurchaseResponse purchaseResponse = cartService.purchaseCourse(accountId);
    apiResponse.ok(purchaseResponse);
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
