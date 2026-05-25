package com.ntt.service;

import com.ntt.dto.request.LessonRequest;
import com.ntt.dto.response.LessonResponse;
import com.ntt.dto.response.PageResponse;
import com.ntt.pojo.User;

public interface LessonService {

    PageResponse<LessonResponse> listByCourse(Long courseId, int page, int size);

    PageResponse<LessonResponse> listByCoursePublic(Long courseId, int page, int size);

    LessonResponse create(User instructor, Long courseId, LessonRequest request, boolean isAdmin);

    LessonResponse update(User instructor, Long courseId, Long lessonId, LessonRequest request, boolean isAdmin);

    void delete(User instructor, Long courseId, Long lessonId, boolean isAdmin);
}
