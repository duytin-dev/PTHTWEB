package com.ntt.dto.response;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ntt.pojo.Comment;

import lombok.Getter;

@Getter
public class CommentResponse {

    private Long id;
    private Long courseId;
    private Long lessonId;
    private String lessonSubject;
    private Long userId;
    private String username;
    private String firstName;
    private String lastName;
    private String content;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Ho_Chi_Minh")
    private Date createdDate;

    public CommentResponse(
            Long id,
            Long courseId,
            Long lessonId,
            String lessonSubject,
            Long userId,
            String username,
            String firstName,
            String lastName,
            String content,
            Date createdDate) {
        this.id = id;
        this.courseId = courseId;
        this.lessonId = lessonId;
        this.lessonSubject = lessonSubject;
        this.userId = userId;
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.content = content;
        this.createdDate = createdDate;
    }

    public static CommentResponse from(Comment comment) {
        Long courseId = null;
        Long lessonId = null;
        String lessonSubject = null;
        if (comment.getLessonId() != null) {
            lessonId = comment.getLessonId().getId();
            lessonSubject = comment.getLessonId().getSubject();
            if (comment.getLessonId().getCourseId() != null) {
                courseId = comment.getLessonId().getCourseId().getId();
            }
        }
        Long userId = null;
        String username = null;
        String firstName = null;
        String lastName = null;
        if (comment.getUserId() != null) {
            userId = comment.getUserId().getId();
            username = comment.getUserId().getUsername();
            firstName = comment.getUserId().getFirstName();
            lastName = comment.getUserId().getLastName();
        }
        return new CommentResponse(
                comment.getId(),
                courseId,
                lessonId,
                lessonSubject,
                userId,
                username,
                firstName,
                lastName,
                comment.getContent(),
                comment.getCreatedDate());
    }
}
