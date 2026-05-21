package com.ntt.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ntt.dto.request.CourseRequest;
import com.ntt.dto.response.ApiResponse;
import com.ntt.dto.response.CourseResponse;
import com.ntt.exception.UnauthorizedException;
import com.ntt.pojo.User;
import com.ntt.service.CourseService;
import com.ntt.service.UserService;

@RestController
@RequestMapping("/api/v1/instructor/courses")
public class InstructorCourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CourseResponse>>> myCourses(@AuthenticationPrincipal UserDetails principal) {
        User instructor = requireUser(principal);
        return ResponseEntity.ok(ApiResponse.success("OK", courseService.listByInstructor(instructor)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CourseResponse>> create(
            @Valid @RequestBody CourseRequest request, @AuthenticationPrincipal UserDetails principal) {
        User instructor = requireUser(principal);
        CourseResponse data = courseService.create(instructor, request);
        return ResponseEntity.ok(ApiResponse.success("Tạo khóa học thành công", data));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseResponse>> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody CourseRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        User user = requireUser(principal);
        CourseResponse data = courseService.update(user, id, request, isAdmin(principal));
        return ResponseEntity.ok(ApiResponse.success("Cập nhật khóa học thành công", data));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable("id") Long id, @AuthenticationPrincipal UserDetails principal) {
        User user = requireUser(principal);
        courseService.delete(user, id, isAdmin(principal));
        return ResponseEntity.ok(ApiResponse.success("Xóa khóa học thành công", null));
    }

    private User requireUser(UserDetails principal) {
        if (principal == null) {
            throw new UnauthorizedException("Chưa đăng nhập");
        }
        return userService.getUserByUsername(principal.getUsername());
    }

    private boolean isAdmin(UserDetails principal) {
        return principal.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
