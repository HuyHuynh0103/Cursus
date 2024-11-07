package com.fsa.cursus.controller;


import com.fsa.cursus.model.entity.Account;
import com.fsa.cursus.model.entity.Category;
import com.fsa.cursus.model.entity.Course;
import com.fsa.cursus.model.mapper.CategoryMapper;
import com.fsa.cursus.model.request.CategoryRequest;
import com.fsa.cursus.model.response.ApiResponse;
import com.fsa.cursus.security.CustomUserDetails;
import com.fsa.cursus.service.CategoryService;
import com.fsa.cursus.util.ValidatorUtil;
import com.fsa.cursus.validator.CategoryNameValidator;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CategoryMapper categoryMapper;


    @Autowired
    private CategoryNameValidator categoryNameValidator;

    @GetMapping("/all")
    public ResponseEntity<ApiResponse> getAll() {
        ApiResponse response = new ApiResponse();

        List<Category> category = categoryService.getAllCategories();

        response.ok("ok", categoryMapper.toCategoryRequest(category));

        return ResponseEntity.ok(response);
    }

    @GetMapping("/list")
    public ResponseEntity<ApiResponse> getAllCategories(@RequestParam(defaultValue = "1") Integer currentPage,
                                                    @RequestParam(defaultValue = "5") Integer size) {
        Pageable pageable = PageRequest.of(currentPage - 1, size);
        Page<Category> categoryPage = categoryService.getAllCategories(pageable);

        ApiResponse response = new ApiResponse();

        response.ok("OK", categoryMapper.toCategoryRequest(categoryPage.getContent()));
        response.setPaginationMetadata(categoryPage.getTotalElements(),
                categoryPage.getTotalPages(),
                categoryPage.getNumber(),
                categoryPage.getSize());

            return ResponseEntity.ok(response);

    }
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse> saveOrUpdate(@Valid  @RequestBody CategoryRequest categoryRequest,
             BindingResult bindingResult) {

            ApiResponse apiResponse = new ApiResponse();

        categoryNameValidator.validate(categoryRequest , bindingResult);

        if (bindingResult.hasErrors()){
            HashMap<String, String> error = ValidatorUtil.toErrors(bindingResult.getFieldErrors());
            apiResponse.error("Loi them du lieu", error);
            return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);

        }
        Category category = categoryService.saveOrUpdate(categoryRequest);
        apiResponse.ok("ok", categoryMapper.toCategoryRequest(category));
        return ResponseEntity.ok(apiResponse);
    }

    @PutMapping("/id/{categoryId}")
    public ResponseEntity<ApiResponse> updateCategory(@PathVariable("categoryId") Long id,
                                                      @Valid @RequestBody CategoryRequest categoryRequest,
                                                      BindingResult bindingResult) {

        ApiResponse apiResponse = new ApiResponse();

        categoryNameValidator.validate(categoryRequest ,bindingResult);

        if (bindingResult.hasErrors()) {
            HashMap<String, String> errors = ValidatorUtil.toErrors(bindingResult.getFieldErrors());
            apiResponse.error("Validation errors", errors);
            return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
        }

        // Kiểm tra nếu Category có tồn tại trước khi cập nhật
//        if (!categoryService.getCategoryById(id)) {
//            apiResponse.error("Category not found", null);
//            return new ResponseEntity<>(apiResponse, HttpStatus.NOT_FOUND);
//        }

        categoryRequest.setCategoryId(id);
        Category updatedCategory = categoryService.saveOrUpdate(categoryRequest);

        apiResponse.ok("Category updated successfully", categoryMapper.toCategoryRequest(updatedCategory));

        return ResponseEntity.ok(apiResponse);
    }


    @DeleteMapping("/id/{id}")
    public ResponseEntity<ApiResponse> deleteCategory(@PathVariable Long id, CategoryRequest categoryRequest) {
        Category category = categoryService.getCategoryById(id);

        if (category == null) {
            return ResponseEntity.notFound().build();
        }else{
            categoryRequest.setCategoryId(id);
            categoryRequest.setCategoryName(category.getCategoryName());
            categoryRequest.setCategoryStatus(false);

            categoryService.saveOrUpdate(categoryRequest);
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.ok("ok", categoryMapper.toCategoryRequest(category));
            return ResponseEntity.ok(apiResponse);
        }
        
    }

    @GetMapping("/detail/{categoryId}")
    public  ResponseEntity<ApiResponse> getByCategoryId(@PathVariable Long categoryId, Authentication authentication) {

        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        Account account = customUserDetails.getAccount();

        Category category = categoryService.getCategoryById(categoryId);
        ApiResponse response = new ApiResponse();
        if (category != null) {
            response.ok("OK", categoryMapper.toCategoryRequest(category));

        }else {

            response.ok("Course cannot be found", HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok(response);
    }

}
