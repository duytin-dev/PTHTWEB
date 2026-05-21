package com.ntt.repository;

import java.util.List;
import java.util.Optional;

import com.ntt.pojo.LessonProgress;

public interface LessonProgressRepository {

    Optional<LessonProgress> findByStudentAndLesson(Long studentId, Long lessonId);

    List<LessonProgress> findByStudentAndCourse(Long studentId, Long courseId);

    List<LessonProgress> findByCourseId(Long courseId);

    LessonProgress save(LessonProgress progress);

    LessonProgress update(LessonProgress progress);
}
