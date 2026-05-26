package com.ntt.service.impl;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ntt.dto.request.CommentRequest;
import com.ntt.dto.response.CommentResponse;
import com.ntt.dto.response.PageResponse;
import com.ntt.exception.ForbiddenException;
import com.ntt.exception.InvalidRoleException;
import com.ntt.exception.ResourceNotFoundException;
import com.ntt.pojo.Comment;
import com.ntt.pojo.Course;
import com.ntt.pojo.Lesson;
import com.ntt.pojo.User;
import com.ntt.repository.CommentRepository;
import com.ntt.repository.CourseRepository;
import com.ntt.repository.LessonRepository;
import com.ntt.repository.ManageCourseRepository;
import com.ntt.service.CommentService;

@Service
@Transactional
public class CommentServiceImpl implements CommentService {

    private static final int MAX_PAGE_SIZE = 20;
    private static final String STATUS_ENROLLED = "ENROLLED";

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private ManageCourseRepository manageCourseRepository;

    @Override
    public PageResponse<CommentResponse> listByCoursePublic(Long courseId, int page, int size) {
        requireActiveCourse(courseId);
        return listPagedByCourse(courseId, page, size);
    }

    @Override
    public PageResponse<CommentResponse> listByLessonPublic(Long courseId, Long lessonId, int page, int size) {
        requireActiveCourse(courseId);
        requireLessonInCourse(lessonId, courseId);
        return listPagedByLesson(lessonId, page, size);
    }

    @Override
    public CommentResponse create(User student, Long courseId, Long lessonId, CommentRequest request) {
        requireStudent(student);
        requireEnrolled(student.getId(), courseId);
        Lesson lesson = requireLessonInCourse(lessonId, courseId);

        Comment comment = new Comment();
        comment.setUserId(student);
        comment.setLessonId(lesson);
        comment.setContent(request.getContent().trim());
        comment.setActive(true);
        comment.setCreatedDate(new Date());
        comment = commentRepository.save(comment);
        return CommentResponse.from(commentRepository.findById(comment.getId()).orElse(comment));
    }

    @Override
    public void delete(User actor, Long commentId, boolean isAdmin) {
        Comment comment = commentRepository
                .findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bình luận"));

        if (isAdmin) {
            commentRepository.delete(comment);
            return;
        }

        if (comment.getUserId() != null && comment.getUserId().getId().equals(actor.getId())) {
            commentRepository.delete(comment);
            return;
        }

        if ("INSTRUCTOR".equalsIgnoreCase(actor.getRole())) {
            Long courseId =
                    comment.getLessonId() != null && comment.getLessonId().getCourseId() != null
                            ? comment.getLessonId().getCourseId().getId()
                            : null;
            if (courseId != null) {
                Course course = courseRepository.findById(courseId);
                if (course != null
                        && course.getInstructorId() != null
                        && course.getInstructorId().getId().equals(actor.getId())) {
                    commentRepository.delete(comment);
                    return;
                }
            }
        }

        throw new ForbiddenException("Bạn không có quyền xóa bình luận này");
    }

    private PageResponse<CommentResponse> listPagedByCourse(Long courseId, int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        int safePage = Math.max(page, 0);
        long total = commentRepository.countByCourseId(courseId);
        List<CommentResponse> content = commentRepository.findByCourseId(courseId, safePage, safeSize).stream()
                .map(CommentResponse::from)
                .toList();
        return new PageResponse<>(content, safePage, safeSize, total);
    }

    private PageResponse<CommentResponse> listPagedByLesson(Long lessonId, int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        int safePage = Math.max(page, 0);
        long total = commentRepository.countByLessonId(lessonId);
        List<CommentResponse> content = commentRepository.findByLessonId(lessonId, safePage, safeSize).stream()
                .map(CommentResponse::from)
                .toList();
        return new PageResponse<>(content, safePage, safeSize, total);
    }

    private Course requireActiveCourse(Long courseId) {
        Course course = courseRepository.findById(courseId);
        if (course == null || !Boolean.TRUE.equals(course.getActive())) {
            throw new ResourceNotFoundException("Không tìm thấy khóa học");
        }
        return course;
    }

    private Lesson requireLessonInCourse(Long lessonId, Long courseId) {
        Lesson lesson = lessonRepository.findById(lessonId);
        if (lesson == null
                || lesson.getCourseId() == null
                || !courseId.equals(lesson.getCourseId().getId())) {
            throw new ResourceNotFoundException("Không tìm thấy bài học trong khóa học");
        }
        return lesson;
    }

    private void requireEnrolled(Long studentId, Long courseId) {
        if (manageCourseRepository
                .findActiveEnrollment(studentId, courseId, STATUS_ENROLLED)
                .isEmpty()) {
            throw new ForbiddenException("Bạn phải đăng ký khóa học mới được bình luận");
        }
    }

    private void requireStudent(User user) {
        if (user == null) {
            throw new ForbiddenException("Không xác định được người dùng");
        }
        if (!"STUDENT".equalsIgnoreCase(user.getRole())) {
            throw new InvalidRoleException("Chỉ sinh viên mới được bình luận");
        }
    }
}
