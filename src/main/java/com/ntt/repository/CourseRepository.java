package com.ntt.repository;

import java.util.List;

import com.ntt.pojo.Course;

public interface CourseRepository {

    Course findById(Long id);

    Course findByIdWithDetails(Long id);

    List<Course> findByInstructorId(Long instructorId);

    Course save(Course course);

    Course update(Course course);

    void delete(Course course);

    long countSearch(CourseSearchCriteria criteria);

    List<Course> search(CourseSearchCriteria criteria);

    List<Course> findActiveForCompare(Long categoryId, String keyword, int limit);

    List<Course> findActiveByIds(List<Long> courseIds);
}
