package com.ntt.service;

import com.ntt.dto.request.CommentRequest;
import com.ntt.dto.response.CommentResponse;
import com.ntt.dto.response.PageResponse;
import com.ntt.pojo.User;

public interface CommentService {

    PageResponse<CommentResponse> listByCoursePublic(Long courseId, int page, int size);

    PageResponse<CommentResponse> listByLessonPublic(Long courseId, Long lessonId, int page, int size);

    CommentResponse create(User student, Long courseId, Long lessonId, CommentRequest request);

    void delete(User actor, Long commentId, boolean isAdmin);
}
