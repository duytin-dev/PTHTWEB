package com.ntt.service;

import com.ntt.dto.request.CourseRequest;
import com.ntt.dto.response.CourseResponse;
import com.ntt.dto.response.PageResponse;
import com.ntt.pojo.User;

public interface CourseService {

    PageResponse<CourseResponse> searchPublic(
            String keyword,
            String instructorUsername,
            Long categoryId,
            java.math.BigDecimal minPrice,
            java.math.BigDecimal maxPrice,
            String sortBy,
            String sortDir,
            int page,
            int size);

    CourseResponse getPublicById(Long id);

    CourseResponse create(User instructor, CourseRequest request);

    CourseResponse update(User instructor, Long courseId, CourseRequest request, boolean isAdmin);

    void delete(User instructor, Long courseId, boolean isAdmin);

    java.util.List<CourseResponse> listByInstructor(User instructor);
}
