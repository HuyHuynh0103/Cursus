package com.fsa.cursus.service;

import com.fsa.cursus.model.entity.Category;
import com.fsa.cursus.model.request.CategoryRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface    CategoryService {

    Category saveOrUpdate(CategoryRequest categoryRequest);

    Category getCategoryById(Long id);

    Page<Category> getAllCategories(Pageable pageable);

    List<Category> getAllCategories();

    List<Category> getCategoriesByCourse(Long courseId);
}
