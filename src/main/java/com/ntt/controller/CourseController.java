package com.ntt.controller;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ntt.dto.response.ApiResponse;
import com.ntt.dto.response.CommentResponse;
import com.ntt.dto.response.CourseResponse;
import com.ntt.dto.response.LessonResponse;
import com.ntt.dto.response.PageResponse;
import com.ntt.service.CommentService;
import com.ntt.service.CourseService;
import com.ntt.service.LessonService;

@RestController
@RequestMapping("/api/v1/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private LessonService lessonService;

    @Autowired
    private CommentService commentService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CourseResponse>>> search(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "instructor", required = false) String instructor,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "minPrice", required = false) BigDecimal minPrice,
            @RequestParam(value = "maxPrice", required = false) BigDecimal maxPrice,
            @RequestParam(value = "sortBy", defaultValue = "subject") String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "asc") String sortDir,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        PageResponse<CourseResponse> data = courseService.searchPublic(
                keyword, instructor, categoryId, minPrice, maxPrice, sortBy, sortDir, page, size);
        return ResponseEntity.ok(ApiResponse.success("OK", data));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseResponse>> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(ApiResponse.success("OK", courseService.getPublicById(id)));
    }

    @GetMapping("/{id}/lessons")
    public ResponseEntity<ApiResponse<PageResponse<LessonResponse>>> listLessons(
            @PathVariable("id") Long id,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success("OK", lessonService.listByCoursePublic(id, page, size)));
    }

    @GetMapping("/{id}/comments")
    public ResponseEntity<ApiResponse<PageResponse<CommentResponse>>> listCourseComments(
            @PathVariable("id") Long id,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success("OK", commentService.listByCoursePublic(id, page, size)));
    }

    @GetMapping("/{courseId}/lessons/{lessonId}/comments")
    public ResponseEntity<ApiResponse<PageResponse<CommentResponse>>> listLessonComments(
            @PathVariable("courseId") Long courseId,
            @PathVariable("lessonId") Long lessonId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        return ResponseEntity.ok(
                ApiResponse.success("OK", commentService.listByLessonPublic(courseId, lessonId, page, size)));
    }
}
