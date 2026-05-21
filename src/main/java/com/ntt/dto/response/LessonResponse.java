package com.ntt.dto.response;

import com.ntt.pojo.Lesson;

import lombok.Getter;

@Getter
public class LessonResponse {

    private Long id;
    private Long courseId;
    private String subject;
    private String content;
    private String image;
    private String video;
    private Integer lessonOrder;
    private boolean active;

    public LessonResponse(
            Long id,
            Long courseId,
            String subject,
            String content,
            String image,
            String video,
            Integer lessonOrder,
            boolean active) {
        this.id = id;
        this.courseId = courseId;
        this.subject = subject;
        this.content = content;
        this.image = image;
        this.video = video;
        this.lessonOrder = lessonOrder;
        this.active = active;
    }

    public static LessonResponse from(Lesson lesson) {
        Long courseId = lesson.getCourseId() != null ? lesson.getCourseId().getId() : null;
        return new LessonResponse(
                lesson.getId(),
                courseId,
                lesson.getSubject(),
                lesson.getContent(),
                lesson.getImage(),
                lesson.getVideo(),
                lesson.getLessonOrder(),
                Boolean.TRUE.equals(lesson.getActive()));
    }
}
