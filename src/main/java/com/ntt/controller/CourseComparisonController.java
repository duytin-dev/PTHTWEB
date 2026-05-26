package com.ntt.controller;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ntt.dto.request.CourseCompareRequest;
import com.ntt.dto.response.ApiResponse;
import com.ntt.dto.response.CourseComparisonResponse;
import com.ntt.service.CourseComparisonService;

@RestController
@RequestMapping("/api/v1/courses/compare")
public class CourseComparisonController {

    @Autowired
    private CourseComparisonService courseComparisonService;

    @GetMapping
    public ResponseEntity<ApiResponse<CourseComparisonResponse>> compareByCategory(
            @RequestParam("categoryId") Long categoryId,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        return ResponseEntity.ok(
                ApiResponse.success("OK", courseComparisonService.compareByCategory(categoryId, keyword, limit)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CourseComparisonResponse>> compare(
            @Valid @RequestBody CourseCompareRequest request) {
        return ResponseEntity.ok(ApiResponse.success("OK", courseComparisonService.compare(request)));
    }
}
