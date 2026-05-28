package com.ntt.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ntt.dto.response.ApiResponse;
import com.ntt.dto.response.ChatJoinResponse;
import com.ntt.dto.response.FirebaseTokenResponse;
import com.ntt.exception.UnauthorizedException;
import com.ntt.pojo.User;
import com.ntt.service.FirebaseChatService;
import com.ntt.service.UserService;

@RestController
@RequestMapping("/api/v1/chat")
public class ChatController {

    @Autowired
    private FirebaseChatService firebaseChatService;

    @Autowired
    private UserService userService;

    @PostMapping("/firebase-token")
    public ResponseEntity<ApiResponse<FirebaseTokenResponse>> createFirebaseToken(
            @AuthenticationPrincipal UserDetails principal) {
        User user = requireUser(principal);
        FirebaseTokenResponse data = firebaseChatService.createFirebaseToken(user);
        return ResponseEntity.ok(ApiResponse.success("Tạo Firebase token thành công", data));
    }

    @PostMapping("/courses/{courseId}/join")
    public ResponseEntity<ApiResponse<ChatJoinResponse>> joinCourseRoom(
            @PathVariable("courseId") Long courseId, @AuthenticationPrincipal UserDetails principal) {
        User user = requireUser(principal);
        ChatJoinResponse data = firebaseChatService.joinCourseRoom(user, courseId);
        return ResponseEntity.ok(ApiResponse.success("Tham gia room chat thành công", data));
    }

    private User requireUser(UserDetails principal) {
        if (principal == null) {
            throw new UnauthorizedException("Chưa đăng nhập");
        }
        return userService.getUserByUsername(principal.getUsername());
    }
}
