package com.ntt.service.impl;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ntt.dto.request.CourseCompareRequest;
import com.ntt.dto.response.CourseCompareItemResponse;
import com.ntt.dto.response.CourseComparisonResponse;
import com.ntt.exception.ResourceNotFoundException;
import com.ntt.pojo.Category;
import com.ntt.pojo.Course;
import com.ntt.repository.CategoryRepository;
import com.ntt.repository.CourseRepository;
import com.ntt.repository.LessonRepository;
import com.ntt.service.CourseComparisonService;

@Service
@Transactional
public class CourseComparisonServiceImpl implements CourseComparisonService {

    private static final int MAX_COMPARE_BY_CATEGORY = 10;
    private static final int MIN_COURSES = 2;
    private static final int MAX_COURSES_BY_IDS = 5;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Override
    public CourseComparisonResponse compare(CourseCompareRequest request) {
        if (request.getCourseIds() != null && !request.getCourseIds().isEmpty()) {
            return compareByCourseIds(request.getCourseIds());
        }
        if (request.getCategoryId() != null) {
            return compareByCategory(request.getCategoryId(), request.getKeyword(), MAX_COMPARE_BY_CATEGORY);
        }
        throw new IllegalArgumentException("Gửi categoryId hoặc danh sách courseIds (2–5 khóa) để so sánh");
    }

    @Override
    public CourseComparisonResponse compareByCategory(Long categoryId, String keyword, int limit) {
        requireCategory(categoryId);
        int safeLimit = Math.min(Math.max(limit, MIN_COURSES), MAX_COMPARE_BY_CATEGORY);
        List<Course> courses = courseRepository.findActiveForCompare(categoryId, keyword, safeLimit);
        if (courses.size() < MIN_COURSES) {
            throw new IllegalArgumentException("Cần ít nhất " + MIN_COURSES + " khóa học cùng danh mục để so sánh");
        }
        String categoryName = courses.get(0).getCategoryId() != null
                ? courses.get(0).getCategoryId().getName()
                : null;
        return buildResponse(categoryId, categoryName, keyword, courses);
    }

    @Override
    public CourseComparisonResponse compareByCourseIds(List<Long> courseIds) {
        if (courseIds == null || courseIds.size() < MIN_COURSES) {
            throw new IllegalArgumentException("Chọn ít nhất " + MIN_COURSES + " khóa học để so sánh");
        }
        if (courseIds.size() > MAX_COURSES_BY_IDS) {
            throw new IllegalArgumentException("Chỉ so sánh tối đa " + MAX_COURSES_BY_IDS + " khóa học");
        }

        List<Course> courses = courseRepository.findActiveByIds(courseIds);
        if (courses.size() != courseIds.size()) {
            throw new ResourceNotFoundException("Một hoặc nhiều khóa học không tồn tại hoặc không còn mở");
        }

        Long categoryId = courses.get(0).getCategoryId().getId();
        boolean sameCategory = courses.stream()
                .allMatch(c -> c.getCategoryId() != null
                        && categoryId.equals(c.getCategoryId().getId()));
        if (!sameCategory) {
            throw new IllegalArgumentException("Các khóa học phải cùng danh mục (cùng chủ đề) mới được so sánh");
        }

        String categoryName = courses.get(0).getCategoryId().getName();
        return buildResponse(categoryId, categoryName, null, courses);
    }

    private CourseComparisonResponse buildResponse(
            Long categoryId, String categoryName, String keyword, List<Course> courses) {
        List<CourseCompareItemResponse> items = courses.stream()
                .map(c -> CourseCompareItemResponse.from(
                        c, (int) lessonRepository.countByCourseId(c.getId(), Boolean.TRUE)))
                .toList();

        BigDecimal minPrice = items.stream()
                .map(CourseCompareItemResponse::getPrice)
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .orElse(null);
        BigDecimal maxPrice = items.stream()
                .map(CourseCompareItemResponse::getPrice)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .orElse(null);
        Integer minDuration = items.stream()
                .map(CourseCompareItemResponse::getDuration)
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .orElse(null);
        Integer maxDuration = items.stream()
                .map(CourseCompareItemResponse::getDuration)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .orElse(null);
        int maxLessonCount = items.stream()
                .mapToInt(CourseCompareItemResponse::getLessonCount)
                .max()
                .orElse(0);

        return new CourseComparisonResponse(
                categoryId,
                categoryName,
                keyword,
                items.size(),
                items,
                minPrice,
                maxPrice,
                minDuration,
                maxDuration,
                maxLessonCount);
    }

    private Category requireCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId);
        if (category == null) {
            throw new ResourceNotFoundException("Không tìm thấy danh mục");
        }
        return category;
    }
}
