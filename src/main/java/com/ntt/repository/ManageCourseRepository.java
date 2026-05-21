package com.ntt.repository;

import java.util.List;
import java.util.Optional;

import com.ntt.pojo.ManageCourse;

public interface ManageCourseRepository {

    Optional<ManageCourse> findByStudentAndCourse(Long studentId, Long courseId);

    Optional<ManageCourse> findActiveEnrollment(Long studentId, Long courseId, String status);

    List<ManageCourse> findByStudentIdAndStatus(Long studentId, String status);

    List<ManageCourse> findByCourseIdAndStatus(Long courseId, String status);

    ManageCourse save(ManageCourse enrollment);

    ManageCourse update(ManageCourse enrollment);
}
