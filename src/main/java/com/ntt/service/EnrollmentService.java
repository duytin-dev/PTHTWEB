package com.ntt.service;

import java.util.List;

import com.ntt.dto.response.CourseStudentResponse;
import com.ntt.dto.response.StudentEnrolledCourseResponse;
import com.ntt.pojo.User;

public interface EnrollmentService {

    String STATUS_ENROLLED = "ENROLLED";

    StudentEnrolledCourseResponse enroll(User student, Long courseId);

    StudentEnrolledCourseResponse enrollAfterPayment(User student, Long courseId);

    void cancelEnrollment(User student, Long courseId);

    List<StudentEnrolledCourseResponse> listMyEnrollments(User student);

    List<CourseStudentResponse> listStudentsInCourse(User actor, Long courseId, boolean isAdmin);
}
