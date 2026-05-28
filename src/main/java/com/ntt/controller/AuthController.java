package com.ntt.controller;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ntt.dto.request.LoginRequest;
import com.ntt.dto.request.RegisterRequest;
import com.ntt.dto.response.ApiResponse;
import com.ntt.dto.response.AuthResponse;
import com.ntt.dto.response.UserResponse;
import com.ntt.exception.DuplicateResourceException;
import com.ntt.exception.UnauthorizedException;
import com.ntt.pojo.User;
import com.ntt.service.CloudinaryService;
import com.ntt.service.UserService;
import com.ntt.utils.JwtUtils;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private CloudinaryService cloudinaryService;

    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<UserResponse>> register(
            @Valid @ModelAttribute RegisterRequest req, @RequestPart("avatar") MultipartFile avatarFile)
            throws Exception {
        if (userService.existsByUsername(req.getUsername())) {
            throw new DuplicateResourceException("Username đã tồn tại");
        }
        if (userService.existsByEmail(req.getEmail())) {
            throw new DuplicateResourceException("Email đã tồn tại");
        }

        String avatarUrl = cloudinaryService.uploadAvatar(avatarFile);

        User user = new User();
        user.setUsername(req.getUsername());
        user.setEmail(req.getEmail());
        user.setPassword(req.getPassword());
        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setAvatar(avatarUrl);
        user.setRole(req.getRole());
        user.setActive(req.getActive());

        user = userService.register(user);
        return ResponseEntity.ok(ApiResponse.success("Đăng ký thành công", UserResponse.from(user)));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest req) throws Exception {
        if (!userService.authenticate(req.getUsername(), req.getPassword())) {
            throw new UnauthorizedException("Sai tài khoản hoặc mật khẩu");
        }

        User user = userService.getUserByUsername(req.getUsername());
        userService.validateLoginAllowed(user);

        String token = jwtUtils.generateToken(user.getUsername(), user.getRole());
        AuthResponse data = new AuthResponse(token, user.getUsername(), user.getRole());
        return ResponseEntity.ok(ApiResponse.success("Đăng nhập thành công", data));
    }
}
