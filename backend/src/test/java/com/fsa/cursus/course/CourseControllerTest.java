package com.fsa.cursus.course;


import com.fsa.cursus.controller.CourseController;
import com.fsa.cursus.model.entity.Account;
import com.fsa.cursus.model.entity.Course;
import com.fsa.cursus.model.mapper.CourseMapper;
import com.fsa.cursus.model.request.CourseRequest;
import com.fsa.cursus.model.response.AccountResponse;
import com.fsa.cursus.model.response.ApiResponse;
import com.fsa.cursus.model.response.CourseResponse;
import com.fsa.cursus.security.CustomUserDetails;
import com.fsa.cursus.service.CourseService;
import com.fsa.cursus.service.FileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.validation.BindingResult;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;


import java.util.*;


@ExtendWith(MockitoExtension.class)
public class CourseControllerTest {

    @Mock
    private CourseService courseService;

    @Mock
    private CourseMapper courseMapper;

    @Mock
    private FileService fileService;

    @InjectMocks
    private CourseController courseController;

    @Mock
    private Authentication authentication; // Mock the Authentication object

    @Mock
    private CustomUserDetails customUserDetails; // Mock the CustomUserDetails


    @BeforeEach
    public void setUp() {

    }

    @Test
    public void getAllCourses() {
        Pageable pageable = PageRequest.of(0, 10);
        Course course = new Course();
        Page<Course> coursePage = new PageImpl<>(Collections.singletonList(course));
        when(courseService.getAllCourses(pageable)).thenReturn(coursePage);
        when(courseMapper.toCourse(anyList())).thenReturn(Collections.singletonList(new CourseResponse()));

        ResponseEntity<ApiResponse> response = courseController.getAllCourse(1, 10);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(courseService, times(1)).getAllCourses(pageable);
    }

    @Test
    public void getCourseById() {
        Course course = new Course();
        when(courseService.getCourseById(anyLong())).thenReturn(course);
        when(courseMapper.toCourse(any(Course.class))).thenReturn(new CourseResponse());

        ResponseEntity<ApiResponse> response = courseController.getByCourseId(5L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(courseService, times(1)).getCourseById(5L);
    }

    @Test
    public void updateCourse() {
        CourseRequest courseRequest = new CourseRequest();
        Course course = new Course();
        courseRequest.setDescription("test description");
        courseRequest.setName("test name");
        BindingResult bindingResult = mock(BindingResult.class);

        when(bindingResult.hasErrors()).thenReturn(false);
        when(courseService.getCourseById(anyLong())).thenReturn(course);
        when(courseService.saveCourse(any())).thenReturn(course);
        when(courseMapper.toCourse(any(Course.class))).thenReturn(new CourseResponse());

        ResponseEntity<ApiResponse> response = courseController.updateCourse(5L, courseRequest, bindingResult, null);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(courseService, times(1)).saveCourse(courseRequest);
    }

    @Test
    public void saveCourse() {
        //set up authorized account
        Account mockAccount = new Account();
        mockAccount.setAccountId(6L);
        mockAccount.setUsername("InstructorHuy");
        mockAccount.setPassword("123");
        mockAccount.setRole("INSTRUCTOR");

        // Set up the customUserDetails mock to return the mock account
        when(customUserDetails.getAccount()).thenReturn(mockAccount);

        // Mock the Authentication object to return the customUserDetails
        when(authentication.getPrincipal()).thenReturn(customUserDetails);

        CourseRequest courseRequest = new CourseRequest();
        Course course = new Course(0L, "test course", "test", null, "test", 120, 59.9, 0L, 0L);

        courseRequest.setName(course.getName());
        courseRequest.setDescription(course.getDescription());

        Set<Long> categories = new HashSet<>();
        categories.add(1L);

        courseRequest.setCategoryIds(categories);
        courseRequest.setPrice(courseRequest.getPrice());
        courseRequest.setTotalDuration(courseRequest.getTotalDuration());
        courseRequest.setSummary(courseRequest.getSummary());

        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.hasErrors()).thenReturn(false);

        when(courseService.saveCourse(any())).thenReturn(course);
        when(courseMapper.toCourse(any(Course.class))).thenReturn(new CourseResponse());

        ResponseEntity<ApiResponse> response = courseController.saveCourse(courseRequest, bindingResult, null, authentication);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        verify(courseService, times(1)).saveCourse(courseRequest);
    }

    @Test
    public void getCourseByAccount(){
        //set up authorized account
        Account mockAccount = new Account();
        mockAccount.setAccountId(6L);
        mockAccount.setUsername("InstructorHuy");
        mockAccount.setPassword("123");
        mockAccount.setRole("INSTRUCTOR");

        // Set up the customUserDetails mock to return the mock account
        when(customUserDetails.getAccount()).thenReturn(mockAccount);

        // Mock the Authentication object to return the customUserDetails
        when(authentication.getPrincipal()).thenReturn(customUserDetails);

        Pageable pageable = PageRequest.of(0, 10);
        Course course = new Course();
        Page<Course> coursePage = new PageImpl<>(Collections.singletonList(course));
        when(courseService.getByAccount(6L, pageable)).thenReturn(coursePage);
        when(courseMapper.toCourse(anyList())).thenReturn(Collections.singletonList(new CourseResponse()));

        ResponseEntity<ApiResponse> response = courseController.getByAccount(1, 10, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(courseService, times(1)).getByAccount(6L, pageable);

    }
}
