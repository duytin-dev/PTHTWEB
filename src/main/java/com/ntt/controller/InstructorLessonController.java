package com.ntt.controller;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ntt.dto.request.LessonRequest;
import com.ntt.dto.response.ApiResponse;
import com.ntt.dto.response.LessonResponse;
import com.ntt.dto.response.PageResponse;
import com.ntt.exception.UnauthorizedException;
import com.ntt.pojo.User;
import com.ntt.service.LessonService;
import com.ntt.service.UserService;

@RestController
@RequestMapping("/api/v1/instructor/courses/{courseId}/lessons")
public class InstructorLessonController {

    @Autowired
    private LessonService lessonService;

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<LessonResponse>>> list(
            @PathVariable("courseId") Long courseId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success("OK", lessonService.listByCourse(courseId, page, size)));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<LessonResponse>> createJson(
            @PathVariable("courseId") Long courseId,
            @Valid @RequestBody LessonRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        User user = requireUser(principal);
        LessonResponse data = lessonService.create(user, courseId, request, isAdmin(principal));
        return ResponseEntity.ok(ApiResponse.success("Tạo bài học thành công", data));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<LessonResponse>> createMultipart(
            @PathVariable("courseId") Long courseId,
            @Valid @ModelAttribute LessonRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        User user = requireUser(principal);
        LessonResponse data = lessonService.create(user, courseId, request, isAdmin(principal));
        return ResponseEntity.ok(ApiResponse.success("Tạo bài học thành công", data));
    }

    @PutMapping(value = "/{lessonId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<LessonResponse>> updateJson(
            @PathVariable("courseId") Long courseId,
            @PathVariable("lessonId") Long lessonId,
            @Valid @RequestBody LessonRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        User user = requireUser(principal);
        LessonResponse data = lessonService.update(user, courseId, lessonId, request, isAdmin(principal));
        return ResponseEntity.ok(ApiResponse.success("Cập nhật bài học thành công", data));
    }

    @PutMapping(value = "/{lessonId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<LessonResponse>> updateMultipart(
            @PathVariable("courseId") Long courseId,
            @PathVariable("lessonId") Long lessonId,
            @Valid @ModelAttribute LessonRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        User user = requireUser(principal);
        LessonResponse data = lessonService.update(user, courseId, lessonId, request, isAdmin(principal));
        return ResponseEntity.ok(ApiResponse.success("Cập nhật bài học thành công", data));
    }

    @DeleteMapping("/{lessonId}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable("courseId") Long courseId,
            @PathVariable("lessonId") Long lessonId,
            @AuthenticationPrincipal UserDetails principal) {
        User user = requireUser(principal);
        lessonService.delete(user, courseId, lessonId, isAdmin(principal));
        return ResponseEntity.ok(ApiResponse.success("Xóa bài học thành công", null));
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
