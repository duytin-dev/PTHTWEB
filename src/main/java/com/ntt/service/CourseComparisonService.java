package com.ntt.service;

import java.util.List;

import com.ntt.dto.request.CourseCompareRequest;
import com.ntt.dto.response.CourseComparisonResponse;

public interface CourseComparisonService {

    CourseComparisonResponse compare(CourseCompareRequest request);

    CourseComparisonResponse compareByCategory(Long categoryId, String keyword, int limit);

    CourseComparisonResponse compareByCourseIds(List<Long> courseIds);
}
