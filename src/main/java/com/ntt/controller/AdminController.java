package com.ntt.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ntt.dto.response.ApiResponse;
import com.ntt.dto.response.UserResponse;
import com.ntt.exception.UnauthorizedException;
import com.ntt.pojo.User;
import com.ntt.service.UserService;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @PutMapping("/instructors/{id}/verify")
    public ResponseEntity<ApiResponse<UserResponse>> verifyInstructor(
            @PathVariable("id") Long instructorId, @AuthenticationPrincipal UserDetails principal) {
        if (principal == null) {
            throw new UnauthorizedException("Chưa đăng nhập. Gửi header: Authorization: Bearer <token_admin>");
        }
        User admin = userService.getUserByUsername(principal.getUsername());
        User instructor = userService.verifyInstructor(instructorId, admin.getId());
        return ResponseEntity.ok(ApiResponse.success("Xác minh giảng viên thành công", UserResponse.from(instructor)));
    }
}
