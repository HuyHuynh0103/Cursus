package com.fsa.cursus.service.impl;

import com.fsa.cursus.model.entity.Account;
import com.fsa.cursus.model.entity.Category;
import com.fsa.cursus.model.entity.Course;
import com.fsa.cursus.model.request.CourseRequest;
import com.fsa.cursus.repository.AccountRepository;
import com.fsa.cursus.repository.CategoryRepository;
import com.fsa.cursus.repository.CourseRepository;
import com.fsa.cursus.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
public class CourseServiceImpl implements CourseService {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private AccountRepository accountRepository;
    @Override
    public Page<Course> getAllCourses(Pageable pageable) {
        return courseRepository.findAll(pageable);
    }

    @Override
    public Course getCourseById(Long courseId) {
        Optional<Course> courseOptional = courseRepository.findById(courseId);
        return courseOptional.orElse(null);
    }

    @Override
    public Page<Course> getByAccount(Long accountId, Pageable pageable) {
        Account account = new Account();
        account.setAccountId(accountId);

        return courseRepository.findByAccount(account, pageable);
    }

    @Override
    public Course saveCourse(CourseRequest request) {
        Course course = null;

        if (request.getCourseId() == 0) {
            course = new Course();
            course.setAccount(accountRepository.findById(request.getTeacherId()).get());
            course.setCreatedAt(request.getCreateAt());
            course.setUpdatedAt(0);
        }else{
            course = getCourseById(request.getCourseId());
            course.setUpdatedAt(request.getUpdateAt());
        }

        course.setName(request.getName());
        course.setDescription(request.getDescription());
        course.setSummary(request.getSummary());
        course.setPrice(request.getPrice());
        course.setTotalDuration(request.getTotalDuration());

        if (request.getImage() != null) {
            course.setImage(request.getImage());
        }


        Set<Long> categories = request.getCategoryIds();
        Set<Category> categoriesSet = new HashSet<>();
        for (Long categoryId : categories) {
            categoriesSet.add(categoryRepository.findById(categoryId).get());
        }
        course.setCategorySet(categoriesSet);

        return courseRepository.save(course);
    }

    @Override
    public Set<Category> getCategoriesByCourseId(Long courseId) {
        return courseRepository.findCategoriesByCourseId(courseId);
    }

    @Override
    public Long countAllCourses() {
        return courseRepository.count();
    }

    @Override
    public Long countAllCoursesByAccount(Long accountId) {
        return courseRepository.countCourseByAccount(new Account(accountId));
    }
}
