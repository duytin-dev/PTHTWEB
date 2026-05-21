package com.ntt.service.impl;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.ntt.dto.request.LessonRequest;
import com.ntt.dto.response.LessonResponse;
import com.ntt.exception.ForbiddenException;
import com.ntt.exception.ResourceNotFoundException;
import com.ntt.pojo.Course;
import com.ntt.pojo.Lesson;
import com.ntt.pojo.User;
import com.ntt.repository.CourseRepository;
import com.ntt.repository.LessonRepository;
import com.ntt.service.CloudinaryService;
import com.ntt.service.LessonService;
import com.ntt.service.UserService;

@Service
@Transactional
public class LessonServiceImpl implements LessonService {

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private CloudinaryService cloudinaryService;

    @Override
    public List<LessonResponse> listByCourse(Long courseId) {
        requireCourse(courseId);
        return lessonRepository.findByCourseId(courseId).stream()
                .map(LessonResponse::from)
                .toList();
    }

    @Override
    public LessonResponse create(User instructor, Long courseId, LessonRequest request, boolean isAdmin) {
        Course course = requireCourse(courseId);
        assertCanManage(instructor, course, isAdmin);
        if (!isAdmin) {
            userService.requireVerifiedInstructor(instructor);
        }

        requireContentOrVideo(request, null);
        Lesson lesson = new Lesson();
        applyRequest(lesson, request, course, false);
        if (lesson.getActive() == null) {
            lesson.setActive(true);
        }
        if (lesson.getCreatedDate() == null) {
            lesson.setCreatedDate(new Date());
        }
        lesson = lessonRepository.save(lesson);
        return LessonResponse.from(lesson);
    }

    @Override
    public LessonResponse update(
            User instructor, Long courseId, Long lessonId, LessonRequest request, boolean isAdmin) {
        Course course = requireCourse(courseId);
        assertCanManage(instructor, course, isAdmin);
        if (!isAdmin) {
            userService.requireVerifiedInstructor(instructor);
        }

        Lesson lesson = requireLessonInCourse(lessonId, courseId);
        requireContentOrVideo(request, lesson);
        applyRequest(lesson, request, course, true);
        lesson.setUpdatedDate(new Date());
        lesson = lessonRepository.update(lesson);
        return LessonResponse.from(lesson);
    }

    @Override
    public void delete(User instructor, Long courseId, Long lessonId, boolean isAdmin) {
        Course course = requireCourse(courseId);
        assertCanManage(instructor, course, isAdmin);
        if (!isAdmin) {
            userService.requireVerifiedInstructor(instructor);
        }
        Lesson lesson = requireLessonInCourse(lessonId, courseId);
        lessonRepository.delete(lesson);
    }

    private Course requireCourse(Long courseId) {
        Course course = courseRepository.findById(courseId);
        if (course == null) {
            throw new ResourceNotFoundException("Không tìm thấy khóa học");
        }
        return course;
    }

    private Lesson requireLessonInCourse(Long lessonId, Long courseId) {
        Lesson lesson = lessonRepository.findById(lessonId);
        if (lesson == null
                || lesson.getCourseId() == null
                || !courseId.equals(lesson.getCourseId().getId())) {
            throw new ResourceNotFoundException("Không tìm thấy bài học");
        }
        return lesson;
    }

    private void assertCanManage(User user, Course course, boolean isAdmin) {
        if (isAdmin) {
            return;
        }
        if (course.getInstructorId() == null
                || !course.getInstructorId().getId().equals(user.getId())) {
            throw new ForbiddenException("Bạn không có quyền quản lý khóa học này");
        }
    }

    private void requireContentOrVideo(LessonRequest request, Lesson existing) {
        boolean hasText = hasText(request.getContent());
        boolean hasVideoFile = hasFile(request.getVideo());
        boolean hasStoredVideo = existing != null
                && existing.getVideo() != null
                && !existing.getVideo().isBlank();
        if (!hasText && !hasVideoFile && !hasStoredVideo) {
            throw new IllegalArgumentException("Bài học cần mô tả (content) hoặc video");
        }
    }

    private void applyRequest(Lesson lesson, LessonRequest request, Course course, boolean partialMedia) {
        lesson.setSubject(request.getSubject());
        if (hasText(request.getContent())) {
            lesson.setContent(request.getContent().trim());
        } else if (!partialMedia) {
            lesson.setContent("");
        }
        if (!partialMedia || hasFile(request.getImage())) {
            if (hasFile(request.getImage())) {
                lesson.setImage(cloudinaryService.uploadLessonImage(request.getImage()));
            } else if (!partialMedia) {
                lesson.setImage(null);
            }
        }
        if (!partialMedia || hasFile(request.getVideo())) {
            if (hasFile(request.getVideo())) {
                lesson.setVideo(cloudinaryService.uploadLessonVideo(request.getVideo()));
            } else if (!partialMedia) {
                lesson.setVideo(null);
            }
        }
        lesson.setLessonOrder(request.getLessonOrder());
        lesson.setCourseId(course);
        if (request.getActive() != null) {
            lesson.setActive(request.getActive());
        }
    }

    private static boolean hasFile(MultipartFile file) {
        return file != null && !file.isEmpty();
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
