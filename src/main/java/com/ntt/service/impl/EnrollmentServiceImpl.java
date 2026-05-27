package com.ntt.service.impl;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ntt.dto.response.CourseStudentResponse;
import com.ntt.dto.response.StudentEnrolledCourseResponse;
import com.ntt.exception.DuplicateResourceException;
import com.ntt.exception.ForbiddenException;
import com.ntt.exception.InvalidRoleException;
import com.ntt.exception.ResourceNotFoundException;
import com.ntt.pojo.Course;
import com.ntt.pojo.ManageCourse;
import com.ntt.pojo.User;
import com.ntt.repository.CourseRepository;
import com.ntt.repository.ManageCourseRepository;
import com.ntt.service.EnrollmentService;

@Service
@Transactional
public class EnrollmentServiceImpl implements EnrollmentService {

    public static final String STATUS_CANCELLED = "CANCELLED";

    @Autowired
    private ManageCourseRepository manageCourseRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Override
    public StudentEnrolledCourseResponse enroll(User student, Long courseId) {
        requireStudent(student);

        Course course = courseRepository.findByIdWithDetails(courseId);
        if (course == null || !Boolean.TRUE.equals(course.getActive())) {
            throw new ResourceNotFoundException("Không tìm thấy khóa học hoặc khóa học không còn mở");
        }

        if (course.getInstructorId() != null && course.getInstructorId().getId().equals(student.getId())) {
            throw new ForbiddenException("Giảng viên không thể đăng ký khóa học của chính mình");
        }

        if (isPaidCourse(course)) {
            throw new IllegalArgumentException(
                    "Khóa học có phí. Gọi POST /api/v1/student/courses/" + courseId + "/checkout để thanh toán MoMo");
        }

        return completeEnrollment(student, course, courseId);
    }

    @Override
    public StudentEnrolledCourseResponse enrollAfterPayment(User student, Long courseId) {
        requireStudent(student);

        Course course = courseRepository.findByIdWithDetails(courseId);
        if (course == null || !Boolean.TRUE.equals(course.getActive())) {
            throw new ResourceNotFoundException("Không tìm thấy khóa học hoặc khóa học không còn mở");
        }

        return completeEnrollment(student, course, courseId);
    }

    private StudentEnrolledCourseResponse completeEnrollment(User student, Course course, Long courseId) {
        if (course.getInstructorId() != null && course.getInstructorId().getId().equals(student.getId())) {
            throw new ForbiddenException("Giảng viên không thể đăng ký khóa học của chính mình");
        }

        if (manageCourseRepository
                .findActiveEnrollment(student.getId(), courseId, STATUS_ENROLLED)
                .isPresent()) {
            throw new DuplicateResourceException("Bạn đã đăng ký khóa học này");
        }

        ManageCourse enrollment = manageCourseRepository
                .findByStudentAndCourse(student.getId(), courseId)
                .orElse(null);

        if (enrollment != null) {
            enrollment.setStatus(STATUS_ENROLLED);
            enrollment.setActive(true);
            enrollment.setUpdatedDate(new Date());
            enrollment = manageCourseRepository.update(enrollment);
        } else {
            enrollment = new ManageCourse();
            enrollment.setStudentId(student);
            enrollment.setCourseId(course);
            enrollment.setStatus(STATUS_ENROLLED);
            enrollment.setActive(true);
            enrollment.setCreatedDate(new Date());
            enrollment = manageCourseRepository.save(enrollment);
        }

        return StudentEnrolledCourseResponse.from(manageCourseRepository
                .findActiveEnrollment(student.getId(), courseId, STATUS_ENROLLED)
                .orElse(enrollment));
    }

    private static boolean isPaidCourse(Course course) {
        return course.getPrice() != null && course.getPrice().signum() > 0;
    }

    @Override
    public void cancelEnrollment(User student, Long courseId) {
        requireStudent(student);

        ManageCourse enrollment = manageCourseRepository
                .findActiveEnrollment(student.getId(), courseId, STATUS_ENROLLED)
                .orElseThrow(() -> new ResourceNotFoundException("Bạn chưa đăng ký khóa học này"));

        enrollment.setStatus(STATUS_CANCELLED);
        enrollment.setUpdatedDate(new Date());
        manageCourseRepository.update(enrollment);
    }

    @Override
    public List<StudentEnrolledCourseResponse> listMyEnrollments(User student) {
        requireStudent(student);
        return manageCourseRepository.findByStudentIdAndStatus(student.getId(), STATUS_ENROLLED).stream()
                .map(StudentEnrolledCourseResponse::from)
                .toList();
    }

    @Override
    public List<CourseStudentResponse> listStudentsInCourse(User actor, Long courseId, boolean isAdmin) {
        Course course = courseRepository.findByIdWithDetails(courseId);
        if (course == null) {
            throw new ResourceNotFoundException("Không tìm thấy khóa học");
        }

        if (!isAdmin) {
            if (!"INSTRUCTOR".equalsIgnoreCase(actor.getRole())) {
                throw new ForbiddenException("Chỉ giảng viên hoặc admin mới xem danh sách sinh viên");
            }
            if (course.getInstructorId() == null
                    || !course.getInstructorId().getId().equals(actor.getId())) {
                throw new ForbiddenException("Bạn không có quyền xem sinh viên của khóa học này");
            }
        }

        return manageCourseRepository.findByCourseIdAndStatus(courseId, STATUS_ENROLLED).stream()
                .map(CourseStudentResponse::from)
                .toList();
    }

    private void requireStudent(User user) {
        if (user == null) {
            throw new ForbiddenException("Không xác định được người dùng");
        }
        if (!"STUDENT".equalsIgnoreCase(user.getRole())) {
            throw new InvalidRoleException("Chỉ sinh viên mới được đăng ký khóa học");
        }
    }
}
