package com.fsa.cursus.model.mapper;


import com.fsa.cursus.model.entity.Category;
import com.fsa.cursus.model.entity.Course;
import com.fsa.cursus.model.request.CategoryRequest;
import com.fsa.cursus.model.response.CategoryResponse;
import com.fsa.cursus.model.response.CourseResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class CategoryMapper {

    public CategoryResponse toCategoryRequest(Category category) {
        if (category == null) {
            return null;
        }

        CategoryResponse categoryResponse = new CategoryResponse();
        categoryResponse.setCategoryId(category.getCategoryId());
        categoryResponse.setCategoryName(category.getCategoryName());
        categoryResponse.setCategoryStatus(category.getCategoryStatus());
        return categoryResponse;
    }

    public List<CategoryResponse> toCategoryRequest(List<Category> categories) {
        if (categories == null) { return null; }

        List<CategoryResponse> categoryResponseList = new ArrayList<>();

        for (Category category : categories) {
            CategoryResponse categoryResponse = toCategoryRequest(category);
            categoryResponseList.add(categoryResponse);
        }
        return categoryResponseList;

    }
}
