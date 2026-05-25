package com.ntt.repository;

import java.util.List;
import java.util.Optional;

import com.ntt.pojo.Comment;

public interface CommentRepository {

    Optional<Comment> findById(Long id);

    long countByLessonId(Long lessonId);

    List<Comment> findByLessonId(Long lessonId, int page, int size);

    long countByCourseId(Long courseId);

    List<Comment> findByCourseId(Long courseId, int page, int size);

    Comment save(Comment comment);

    void delete(Comment comment);
}
