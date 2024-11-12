package com.fsa.cursus.service.Impl;
import com.fsa.cursus.model.entity.Category;
import com.fsa.cursus.model.request.CategoryRequest;
import com.fsa.cursus.repository.CategoryRepository;
import com.fsa.cursus.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;


    @Override
    public Category saveOrUpdate(CategoryRequest categoryRequest) {
//        if (categoryRepository.existsByCategoryName(categoryRequest.getCategoryName())) {
//            throw new IllegalArgumentException("Category name must be unique");
//        }


        Category category = null;

        if (categoryRequest.getCategoryId() == 0) {
            category = new Category();
        }else{
            category = getCategoryById(categoryRequest.getCategoryId());
        }

        category.setCategoryName(categoryRequest.getCategoryName());
        category.setCategoryStatus(categoryRequest.getCategoryStatus());

        return categoryRepository.save(category);
    }

    @Override
    public Category getCategoryById(Long id) {
        Optional<Category> categoryOptional = categoryRepository.findById(id);
        return categoryOptional.orElse(null);
    }

    @Override
    public Page<Category> getAllCategories(Pageable pageable) {
        return categoryRepository.findAll(pageable);
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    public List<Category> getCategoriesByCourse(Long courseId) {
        return null;
    }

}
