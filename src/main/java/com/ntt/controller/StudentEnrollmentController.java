package com.ntt.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ntt.dto.response.ApiResponse;
import com.ntt.dto.response.StudentEnrolledCourseResponse;
import com.ntt.exception.UnauthorizedException;
import com.ntt.pojo.User;
import com.ntt.service.EnrollmentService;
import com.ntt.service.UserService;

@RestController
@RequestMapping("/api/v1/student/courses")
public class StudentEnrollmentController {

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private UserService userService;

    @PostMapping("/{courseId}/enroll")
    public ResponseEntity<ApiResponse<StudentEnrolledCourseResponse>> enroll(
            @PathVariable("courseId") Long courseId, @AuthenticationPrincipal UserDetails principal) {
        User student = requireUser(principal);
        StudentEnrolledCourseResponse data = enrollmentService.enroll(student, courseId);
        return ResponseEntity.ok(ApiResponse.success("Đăng ký khóa học thành công", data));
    }

    @GetMapping("/enrolled")
    public ResponseEntity<ApiResponse<List<StudentEnrolledCourseResponse>>> myEnrollments(
            @AuthenticationPrincipal UserDetails principal) {
        User student = requireUser(principal);
        return ResponseEntity.ok(ApiResponse.success("OK", enrollmentService.listMyEnrollments(student)));
    }

    @DeleteMapping("/{courseId}/enroll")
    public ResponseEntity<ApiResponse<Void>> cancel(
            @PathVariable("courseId") Long courseId, @AuthenticationPrincipal UserDetails principal) {
        User student = requireUser(principal);
        enrollmentService.cancelEnrollment(student, courseId);
        return ResponseEntity.ok(ApiResponse.success("Hủy đăng ký thành công", null));
    }

    private User requireUser(UserDetails principal) {
        if (principal == null) {
            throw new UnauthorizedException("Chưa đăng nhập");
        }
        return userService.getUserByUsername(principal.getUsername());
    }
}
