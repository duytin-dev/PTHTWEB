package com.ntt.repository;

import java.util.List;

import com.ntt.pojo.Lesson;

public interface LessonRepository {

    Lesson findById(Long id);

    List<Lesson> findByCourseId(Long courseId);

    Lesson save(Lesson lesson);

    Lesson update(Lesson lesson);

    void delete(Lesson lesson);
}
