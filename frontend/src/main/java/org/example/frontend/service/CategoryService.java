package org.example.frontend.service;

import org.example.frontend.model.request.CategoryRequest;
import org.example.frontend.model.request.CourseRequest;
import org.example.frontend.model.response.ApiResponse;
import org.example.frontend.model.response.CategoryResponse;

public interface CategoryService {
    ApiResponse getAllCategories(int currentPage , int pageSize , String accessToken);

    ApiResponse countAllCategories(String accessToken);

    ApiResponse getCategoryById(Long id, String accessToken);

    ApiResponse updateCategory(CategoryRequest categoryRequest, String accessToken);

    ApiResponse addCategory(CategoryRequest categoryRequest, String accessToken);

    ApiResponse getAll(String accessToken);

    ApiResponse getAllByCourse(CourseRequest courseRequest, String accessToken);
}
