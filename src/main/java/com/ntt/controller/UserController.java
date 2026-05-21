package com.ntt.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ntt.dto.response.ApiResponse;
import com.ntt.pojo.User;
import com.ntt.service.UserService;

@RestController
@RequestMapping("/api/v1")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<String>> hello() {
        return ResponseEntity.ok(ApiResponse.success("OK", "Helllo Tin !"));
    }

    /**
     * Ví dụ: GET .../api/v1/users/admin01 → JSON user (password không trả về nhờ @JsonProperty WRITE_ONLY).
     */
    @GetMapping("/users/{username}")
    public ResponseEntity<ApiResponse<User>> getUserByUsername(@PathVariable("username") String username) {
        User user = userService.getUserByUsername(username);
        if (user == null) {
            return ResponseEntity.status(404).body(ApiResponse.error("User not found"));
        }
        return ResponseEntity.ok(ApiResponse.success("User found", user));
    }

    @GetMapping("/admin/ping")
    public ResponseEntity<ApiResponse<String>> adminPing() {
        return ResponseEntity.ok(ApiResponse.success("OK", "ADMIN OK"));
    }

    @GetMapping("/instructor/ping")
    public ResponseEntity<ApiResponse<String>> instructorPing() {
        return ResponseEntity.ok(ApiResponse.success("OK", "INSTRUCTOR OK"));
    }

    @GetMapping("/student/ping")
    public ResponseEntity<ApiResponse<String>> studentPing() {
        return ResponseEntity.ok(ApiResponse.success("OK", "STUDENT OK"));
    }
}
