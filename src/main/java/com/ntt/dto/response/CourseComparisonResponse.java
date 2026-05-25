package com.ntt.dto.response;

import java.math.BigDecimal;
import java.util.List;

import lombok.Getter;

@Getter
public class CourseComparisonResponse {

    private Long categoryId;
    private String categoryName;
    private String keyword;
    private int comparedCount;
    private List<CourseCompareItemResponse> courses;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Integer minDuration;
    private Integer maxDuration;
    private int maxLessonCount;

    public CourseComparisonResponse(
            Long categoryId,
            String categoryName,
            String keyword,
            int comparedCount,
            List<CourseCompareItemResponse> courses,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Integer minDuration,
            Integer maxDuration,
            int maxLessonCount) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.keyword = keyword;
        this.comparedCount = comparedCount;
        this.courses = courses;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.minDuration = minDuration;
        this.maxDuration = maxDuration;
        this.maxLessonCount = maxLessonCount;
    }
}
