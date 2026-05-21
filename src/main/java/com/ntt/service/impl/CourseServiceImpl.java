package com.ntt.service.impl;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.ntt.dto.request.CourseRequest;
import com.ntt.dto.response.CourseResponse;
import com.ntt.dto.response.PageResponse;
import com.ntt.exception.ForbiddenException;
import com.ntt.exception.ResourceNotFoundException;
import com.ntt.pojo.Category;
import com.ntt.pojo.Course;
import com.ntt.pojo.User;
import com.ntt.repository.CategoryRepository;
import com.ntt.repository.CourseRepository;
import com.ntt.repository.CourseSearchCriteria;
import com.ntt.service.CloudinaryService;
import com.ntt.service.CourseService;
import com.ntt.service.UserService;

@Service
@Transactional
public class CourseServiceImpl implements CourseService {

    private static final int MAX_PAGE_SIZE = 20;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private CloudinaryService cloudinaryService;

    @Override
    public PageResponse<CourseResponse> searchPublic(
            String keyword,
            String instructorUsername,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String sortBy,
            String sortDir,
            int page,
            int size) {
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        int safePage = Math.max(page, 0);

        CourseSearchCriteria criteria = CourseSearchCriteria.builder()
                .keyword(keyword)
                .instructorUsername(instructorUsername)
                .categoryId(categoryId)
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .activeOnly(true)
                .sortBy(sortBy == null || sortBy.isBlank() ? "subject" : sortBy)
                .sortDir(sortDir == null || sortDir.isBlank() ? "asc" : sortDir)
                .page(safePage)
                .size(safeSize)
                .build();

        long total = courseRepository.countSearch(criteria);
        List<CourseResponse> content = courseRepository.search(criteria).stream()
                .map(CourseResponse::from)
                .toList();
        return new PageResponse<>(content, safePage, safeSize, total);
    }

    @Override
    public CourseResponse getPublicById(Long id) {
        Course course = courseRepository.findByIdWithDetails(id);
        if (course == null || !Boolean.TRUE.equals(course.getActive())) {
            throw new ResourceNotFoundException("Không tìm thấy khóa học");
        }
        return CourseResponse.from(course);
    }

    @Override
    public CourseResponse create(User instructor, CourseRequest request) {
        userService.requireVerifiedInstructor(instructor);
        Category category = requireCategory(request.getCategoryId());

        Course course = new Course();
        applyRequest(course, request, category, instructor, false);
        if (course.getActive() == null) {
            course.setActive(true);
        }
        if (course.getCreatedDate() == null) {
            course.setCreatedDate(new Date());
        }
        if (course.getPrice() == null) {
            course.setPrice(BigDecimal.ZERO);
        }

        course = courseRepository.save(course);
        return CourseResponse.from(courseRepository.findByIdWithDetails(course.getId()));
    }

    @Override
    public CourseResponse update(User instructor, Long courseId, CourseRequest request, boolean isAdmin) {
        Course course = requireCourse(courseId);
        assertCanManage(instructor, course, isAdmin);
        if (!isAdmin) {
            userService.requireVerifiedInstructor(instructor);
        }

        Category category = requireCategory(request.getCategoryId());
        applyRequest(course, request, category, course.getInstructorId(), true);
        course.setUpdatedDate(new Date());
        course = courseRepository.update(course);
        return CourseResponse.from(courseRepository.findByIdWithDetails(course.getId()));
    }

    @Override
    public void delete(User instructor, Long courseId, boolean isAdmin) {
        Course course = requireCourse(courseId);
        assertCanManage(instructor, course, isAdmin);
        if (!isAdmin) {
            userService.requireVerifiedInstructor(instructor);
        }
        courseRepository.delete(course);
    }

    @Override
    public List<CourseResponse> listByInstructor(User instructor) {
        return courseRepository.findByInstructorId(instructor.getId()).stream()
                .map(CourseResponse::from)
                .toList();
    }

    private Course requireCourse(Long id) {
        Course course = courseRepository.findByIdWithDetails(id);
        if (course == null) {
            throw new ResourceNotFoundException("Không tìm thấy khóa học");
        }
        return course;
    }

    private Category requireCategory(Long id) {
        Category category = categoryRepository.findById(id);
        if (category == null) {
            throw new ResourceNotFoundException("Không tìm thấy danh mục");
        }
        return category;
    }

    private void assertCanManage(User user, Course course, boolean isAdmin) {
        if (isAdmin) {
            return;
        }
        if (course.getInstructorId() == null
                || !course.getInstructorId().getId().equals(user.getId())) {
            throw new ForbiddenException("Bạn không có quyền quản lý khóa học này");
        }
    }

    private void applyRequest(
            Course course, CourseRequest request, Category category, User instructor, boolean partialMedia) {
        course.setSubject(request.getSubject());
        course.setDescription(request.getDescription());
        if (!partialMedia || hasFile(request.getImage())) {
            if (hasFile(request.getImage())) {
                course.setImage(cloudinaryService.uploadCourseImage(request.getImage()));
            } else if (!partialMedia) {
                course.setImage(null);
            }
        }
        if (!partialMedia || hasFile(request.getVideo())) {
            if (hasFile(request.getVideo())) {
                course.setVideo(cloudinaryService.uploadCourseVideo(request.getVideo()));
            } else if (!partialMedia) {
                course.setVideo(null);
            }
        }
        course.setDuration(request.getDuration());
        course.setPrice(request.getPrice() != null ? request.getPrice() : BigDecimal.ZERO);
        course.setCategoryId(category);
        course.setInstructorId(instructor);
        if (request.getActive() != null) {
            course.setActive(request.getActive());
        }
    }

    private static boolean hasFile(MultipartFile file) {
        return file != null && !file.isEmpty();
    }
}
