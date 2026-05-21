package com.ntt.service.impl;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ntt.dto.request.LessonProgressRequest;
import com.ntt.dto.response.CourseProgressResponse;
import com.ntt.dto.response.LessonProgressItemResponse;
import com.ntt.dto.response.StudentProgressSummaryResponse;
import com.ntt.exception.ForbiddenException;
import com.ntt.exception.InvalidRoleException;
import com.ntt.exception.ResourceNotFoundException;
import com.ntt.pojo.Course;
import com.ntt.pojo.Lesson;
import com.ntt.pojo.LessonProgress;
import com.ntt.pojo.ManageCourse;
import com.ntt.pojo.User;
import com.ntt.repository.CourseRepository;
import com.ntt.repository.LessonProgressRepository;
import com.ntt.repository.LessonRepository;
import com.ntt.repository.ManageCourseRepository;
import com.ntt.service.LessonProgressService;

@Service
@Transactional
public class LessonProgressServiceImpl implements LessonProgressService {

    public static final String STATUS_ENROLLED = "ENROLLED";
    public static final String STATUS_COMPLETED = "COMPLETED";

    @Autowired
    private LessonProgressRepository lessonProgressRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ManageCourseRepository manageCourseRepository;

    @Override
    public LessonProgressItemResponse updateProgress(User student, Long lessonId, LessonProgressRequest request) {
        requireStudent(student);

        Lesson lesson = requireLesson(lessonId);
        Long courseId = lesson.getCourseId().getId();
        requireEnrolled(student.getId(), courseId);

        String status = request.getStatus().trim().toUpperCase();

        LessonProgress progress = lessonProgressRepository
                .findByStudentAndLesson(student.getId(), lessonId)
                .orElse(null);

        if (progress != null) {
            progress.setStatus(status);
            progress.setUpdatedDate(new Date());
            progress = lessonProgressRepository.update(progress);
        } else {
            progress = new LessonProgress();
            progress.setStudentId(student);
            progress.setLessonId(lesson);
            progress.setStatus(status);
            progress.setActive(true);
            progress.setCreatedDate(new Date());
            progress = lessonProgressRepository.save(progress);
        }

        return LessonProgressItemResponse.from(lesson, progress);
    }

    @Override
    public CourseProgressResponse getMyCourseProgress(User student, Long courseId) {
        requireStudent(student);
        requireEnrolled(student.getId(), courseId);

        Course course = courseRepository.findByIdWithDetails(courseId);
        if (course == null) {
            throw new ResourceNotFoundException("Không tìm thấy khóa học");
        }

        List<Lesson> lessons = lessonRepository.findByCourseId(courseId);
        Map<Long, LessonProgress> progressMap =
                lessonProgressRepository.findByStudentAndCourse(student.getId(), courseId).stream()
                        .collect(Collectors.toMap(p -> p.getLessonId().getId(), p -> p));

        List<LessonProgressItemResponse> items = lessons.stream()
                .map(lesson -> LessonProgressItemResponse.from(lesson, progressMap.get(lesson.getId())))
                .toList();

        int total = lessons.size();
        int completed = (int) items.stream()
                .filter(i -> STATUS_COMPLETED.equals(i.getStatus()))
                .count();
        int percent = total == 0 ? 0 : (completed * 100) / total;

        return new CourseProgressResponse(courseId, course.getSubject(), total, completed, percent, items);
    }

    @Override
    public List<StudentProgressSummaryResponse> getCourseProgressForInstructor(
            User actor, Long courseId, boolean isAdmin) {
        Course course = courseRepository.findByIdWithDetails(courseId);
        if (course == null) {
            throw new ResourceNotFoundException("Không tìm thấy khóa học");
        }

        if (!isAdmin) {
            if (!"INSTRUCTOR".equalsIgnoreCase(actor.getRole())) {
                throw new ForbiddenException("Chỉ giảng viên hoặc admin mới xem tiến độ");
            }
            if (course.getInstructorId() == null
                    || !course.getInstructorId().getId().equals(actor.getId())) {
                throw new ForbiddenException("Bạn không có quyền xem tiến độ khóa học này");
            }
        }

        int totalLessons = lessonRepository.findByCourseId(courseId).size();
        List<ManageCourse> enrollments = manageCourseRepository.findByCourseIdAndStatus(courseId, STATUS_ENROLLED);

        List<LessonProgress> allProgress = lessonProgressRepository.findByCourseId(courseId);
        Map<Long, List<LessonProgress>> byStudent = allProgress.stream()
                .collect(Collectors.groupingBy(p -> p.getStudentId().getId()));

        return enrollments.stream()
                .map(enrollment -> {
                    User student = enrollment.getStudentId();
                    List<LessonProgress> studentProgress = byStudent.getOrDefault(student.getId(), List.of());
                    int completed = (int) studentProgress.stream()
                            .filter(p -> STATUS_COMPLETED.equals(p.getStatus()))
                            .count();
                    int percent = totalLessons == 0 ? 0 : (completed * 100) / totalLessons;
                    return new StudentProgressSummaryResponse(
                            student.getId(),
                            student.getUsername(),
                            student.getFirstName(),
                            student.getLastName(),
                            totalLessons,
                            completed,
                            percent);
                })
                .toList();
    }

    private Lesson requireLesson(Long lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId);
        if (lesson == null || lesson.getCourseId() == null) {
            throw new ResourceNotFoundException("Không tìm thấy bài học");
        }
        if (!Boolean.TRUE.equals(lesson.getActive())) {
            throw new ResourceNotFoundException("Bài học không còn hoạt động");
        }
        return lesson;
    }

    private void requireEnrolled(Long studentId, Long courseId) {
        if (manageCourseRepository
                .findActiveEnrollment(studentId, courseId, STATUS_ENROLLED)
                .isEmpty()) {
            throw new ForbiddenException("Bạn phải đăng ký khóa học trước khi học bài");
        }
    }

    private void requireStudent(User user) {
        if (user == null) {
            throw new ForbiddenException("Không xác định được người dùng");
        }
        if (!"STUDENT".equalsIgnoreCase(user.getRole())) {
            throw new InvalidRoleException("Chỉ sinh viên mới cập nhật tiến độ học");
        }
    }
}
