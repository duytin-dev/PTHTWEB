package com.ntt.repository;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CourseSearchCriteria {

    private String keyword;
    private String instructorUsername;
    private Long categoryId;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Boolean activeOnly;
    private String sortBy;
    private String sortDir;
    private int page;
    private int size;
}
