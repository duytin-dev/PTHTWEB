package com.ntt.dto.response;

import java.util.List;

import lombok.Getter;

@Getter
public class CourseProgressResponse {

    private Long courseId;
    private String courseSubject;
    private int totalLessons;
    private int completedLessons;
    private int progressPercent;
    private List<LessonProgressItemResponse> lessons;

    public CourseProgressResponse(
            Long courseId,
            String courseSubject,
            int totalLessons,
            int completedLessons,
            int progressPercent,
            List<LessonProgressItemResponse> lessons) {
        this.courseId = courseId;
        this.courseSubject = courseSubject;
        this.totalLessons = totalLessons;
        this.completedLessons = completedLessons;
        this.progressPercent = progressPercent;
        this.lessons = lessons;
    }
}
