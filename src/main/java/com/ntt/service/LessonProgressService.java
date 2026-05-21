package com.ntt.service;

import java.util.List;

import com.ntt.dto.request.LessonProgressRequest;
import com.ntt.dto.response.CourseProgressResponse;
import com.ntt.dto.response.LessonProgressItemResponse;
import com.ntt.dto.response.StudentProgressSummaryResponse;
import com.ntt.pojo.User;

public interface LessonProgressService {

    LessonProgressItemResponse updateProgress(User student, Long lessonId, LessonProgressRequest request);

    CourseProgressResponse getMyCourseProgress(User student, Long courseId);

    List<StudentProgressSummaryResponse> getCourseProgressForInstructor(User actor, Long courseId, boolean isAdmin);
}
