package com.ntt.dto.response;

import com.ntt.pojo.Lesson;
import com.ntt.pojo.LessonProgress;

import lombok.Getter;

@Getter
public class LessonProgressItemResponse {

    private Long progressId;
    private Long lessonId;
    private String lessonSubject;
    private Integer lessonOrder;
    private String status;

    public LessonProgressItemResponse(
            Long progressId, Long lessonId, String lessonSubject, Integer lessonOrder, String status) {
        this.progressId = progressId;
        this.lessonId = lessonId;
        this.lessonSubject = lessonSubject;
        this.lessonOrder = lessonOrder;
        this.status = status;
    }

    public static LessonProgressItemResponse from(Lesson lesson, LessonProgress progress) {
        if (progress != null) {
            return new LessonProgressItemResponse(
                    progress.getId(),
                    lesson.getId(),
                    lesson.getSubject(),
                    lesson.getLessonOrder(),
                    progress.getStatus());
        }
        return new LessonProgressItemResponse(
                null, lesson.getId(), lesson.getSubject(), lesson.getLessonOrder(), "NOT_STARTED");
    }
}
