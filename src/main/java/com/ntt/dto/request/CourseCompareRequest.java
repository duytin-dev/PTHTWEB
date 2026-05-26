package com.ntt.dto.request;

import java.util.List;

import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourseCompareRequest {

    private Long categoryId;

    private String keyword;

    @Size(min = 2, max = 5, message = "Chọn từ 2 đến 5 khóa học để so sánh")
    private List<Long> courseIds;
}
