package com.ntt.service.impl;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.ntt.dto.response.ChatJoinResponse;
import com.ntt.dto.response.FirebaseTokenResponse;
import com.ntt.exception.ForbiddenException;
import com.ntt.exception.ResourceNotFoundException;
import com.ntt.pojo.Course;
import com.ntt.pojo.User;
import com.ntt.repository.CourseRepository;
import com.ntt.repository.ManageCourseRepository;
import com.ntt.service.EnrollmentService;
import com.ntt.service.FirebaseChatService;

@Service
@Transactional
public class FirebaseChatServiceImpl implements FirebaseChatService {

    @Autowired
    private FirebaseDatabase firebaseDatabase;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ManageCourseRepository manageCourseRepository;

    @Override
    public ChatJoinResponse joinCourseRoom(User user, Long courseId) {
        assertCanJoinCourseChat(user, courseId);

        String roomPath = "rooms/" + courseId;
        String uid = String.valueOf(user.getId());
        long now = System.currentTimeMillis();

        try {
            DatabaseReference roomRef = firebaseDatabase.getReference(roomPath);
            roomRef.child("members").child(uid).setValueAsync(true).get();

            Map<String, Object> profile = new LinkedHashMap<>();
            profile.put("username", user.getUsername());
            profile.put("role", user.getRole());
            profile.put("updatedAt", now);
            roomRef.child("profiles").child(uid).setValueAsync(profile).get();

            roomRef.child("updatedAt").setValueAsync(now);
        } catch (Exception e) {
            throw new IllegalStateException("Không thể cập nhật room chat Firebase", e);
        }

        return new ChatJoinResponse(courseId, roomPath);
    }

    @Override
    public FirebaseTokenResponse createFirebaseToken(User user) {
        if (user == null || user.getId() == null) {
            throw new ForbiddenException("Không xác định được người dùng");
        }
        String uid = String.valueOf(user.getId());
        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("role", user.getRole());
        claims.put("username", user.getUsername());
        try {
            String token = FirebaseAuth.getInstance().createCustomToken(uid, claims);
            return new FirebaseTokenResponse(token, uid);
        } catch (Exception e) {
            throw new IllegalStateException("Không thể tạo Firebase custom token", e);
        }
    }

    private void assertCanJoinCourseChat(User user, Long courseId) {
        if (user == null || user.getId() == null) {
            throw new ForbiddenException("Không xác định được người dùng");
        }
        Course course = courseRepository.findByIdWithDetails(courseId);
        if (course == null || !Boolean.TRUE.equals(course.getActive())) {
            throw new ResourceNotFoundException("Không tìm thấy khóa học");
        }

        String role = user.getRole() == null ? "" : user.getRole().toUpperCase();
        if ("ADMIN".equals(role)) {
            return;
        }

        if ("INSTRUCTOR".equals(role)) {
            if (course.getInstructorId() != null && user.getId().equals(course.getInstructorId().getId())) {
                return;
            }
            throw new ForbiddenException("Chỉ giảng viên của khóa học mới được vào room chat");
        }

        if ("STUDENT".equals(role)) {
            boolean enrolled = manageCourseRepository
                    .findActiveEnrollment(user.getId(), courseId, EnrollmentService.STATUS_ENROLLED)
                    .isPresent();
            if (enrolled) {
                return;
            }
            throw new ForbiddenException("Bạn phải đăng ký khóa học trước khi tham gia chat");
        }

        throw new ForbiddenException("Vai trò hiện tại không được phép tham gia chat");
    }
}
