package com.ntt.controller;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ntt.dto.request.LessonProgressRequest;
import com.ntt.dto.response.ApiResponse;
import com.ntt.dto.response.CourseProgressResponse;
import com.ntt.dto.response.LessonProgressItemResponse;
import com.ntt.exception.UnauthorizedException;
import com.ntt.pojo.User;
import com.ntt.service.LessonProgressService;
import com.ntt.service.UserService;

@RestController
@RequestMapping("/api/v1/student")
public class StudentLessonProgressController {

    @Autowired
    private LessonProgressService lessonProgressService;

    @Autowired
    private UserService userService;

    @PutMapping("/lessons/{lessonId}/progress")
    public ResponseEntity<ApiResponse<LessonProgressItemResponse>> updateProgress(
            @PathVariable("lessonId") Long lessonId,
            @Valid @RequestBody LessonProgressRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        User student = requireUser(principal);
        LessonProgressItemResponse data = lessonProgressService.updateProgress(student, lessonId, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật tiến độ thành công", data));
    }

    @GetMapping("/courses/{courseId}/progress")
    public ResponseEntity<ApiResponse<CourseProgressResponse>> myCourseProgress(
            @PathVariable("courseId") Long courseId, @AuthenticationPrincipal UserDetails principal) {
        User student = requireUser(principal);
        return ResponseEntity.ok(
                ApiResponse.success("OK", lessonProgressService.getMyCourseProgress(student, courseId)));
    }

    private User requireUser(UserDetails principal) {
        if (principal == null) {
            throw new UnauthorizedException("Chưa đăng nhập");
        }
        return userService.getUserByUsername(principal.getUsername());
    }
}
