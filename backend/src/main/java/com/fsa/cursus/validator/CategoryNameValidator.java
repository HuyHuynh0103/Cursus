package com.fsa.cursus.validator;

import com.fsa.cursus.model.request.CategoryRequest;
import com.fsa.cursus.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

@Component
public class CategoryNameValidator implements Validator {

    @Autowired
    private CategoryRepository categoryRepository;



    @Override
    public boolean supports(Class<?> clazz) {
        return CategoryRequest.class.equals(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {

        CategoryRequest categoryRequest = (CategoryRequest) target;
        // Kiểm tra nếu tên danh mục đã tồn tại trong cơ sở dữ liệu
        if (categoryRepository.existsByCategoryNameAndCategoryIdNot(
                categoryRequest.getCategoryName(), categoryRequest.getCategoryId())) {
            errors.rejectValue("categoryName", "error.categoryName.duplicate",
                    "Category name already exists");
        }
    }
}
