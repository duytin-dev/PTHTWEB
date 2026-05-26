package com.ntt.controller;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ntt.dto.request.CommentRequest;
import com.ntt.dto.response.ApiResponse;
import com.ntt.dto.response.CommentResponse;
import com.ntt.exception.UnauthorizedException;
import com.ntt.pojo.User;
import com.ntt.service.CommentService;
import com.ntt.service.UserService;

@RestController
@RequestMapping("/api/v1/student")
public class StudentCommentController {

    @Autowired
    private CommentService commentService;

    @Autowired
    private UserService userService;

    @PostMapping("/courses/{courseId}/lessons/{lessonId}/comments")
    public ResponseEntity<ApiResponse<CommentResponse>> create(
            @PathVariable("courseId") Long courseId,
            @PathVariable("lessonId") Long lessonId,
            @Valid @RequestBody CommentRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        User student = requireUser(principal);
        CommentResponse data = commentService.create(student, courseId, lessonId, request);
        return ResponseEntity.ok(ApiResponse.success("Đăng bình luận thành công", data));
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable("commentId") Long commentId, @AuthenticationPrincipal UserDetails principal) {
        User user = requireUser(principal);
        commentService.delete(user, commentId, isAdmin(principal));
        return ResponseEntity.ok(ApiResponse.success("Xóa bình luận thành công", null));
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
