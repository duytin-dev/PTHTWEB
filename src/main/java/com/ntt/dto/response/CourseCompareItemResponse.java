package com.ntt.dto.response;

import java.math.BigDecimal;

import com.ntt.pojo.Course;

import lombok.Getter;

@Getter
public class CourseCompareItemResponse {

    private Long id;
    private String subject;
    private String description;
    private Integer duration;
    private BigDecimal price;
    private Long categoryId;
    private String categoryName;
    private Long instructorId;
    private String instructorUsername;
    private String instructorName;
    private int lessonCount;

    public CourseCompareItemResponse(
            Long id,
            String subject,
            String description,
            Integer duration,
            BigDecimal price,
            Long categoryId,
            String categoryName,
            Long instructorId,
            String instructorUsername,
            String instructorName,
            int lessonCount) {
        this.id = id;
        this.subject = subject;
        this.description = description;
        this.duration = duration;
        this.price = price;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.instructorId = instructorId;
        this.instructorUsername = instructorUsername;
        this.instructorName = instructorName;
        this.lessonCount = lessonCount;
    }

    public static CourseCompareItemResponse from(Course course, int lessonCount) {
        String instructorName = null;
        String instructorUsername = null;
        Long instructorIdVal = null;
        if (course.getInstructorId() != null) {
            instructorIdVal = course.getInstructorId().getId();
            instructorUsername = course.getInstructorId().getUsername();
            instructorName = course.getInstructorId().getFirstName() + " "
                    + course.getInstructorId().getLastName();
        }
        Long categoryIdVal = null;
        String categoryName = null;
        if (course.getCategoryId() != null) {
            categoryIdVal = course.getCategoryId().getId();
            categoryName = course.getCategoryId().getName();
        }
        return new CourseCompareItemResponse(
                course.getId(),
                course.getSubject(),
                course.getDescription(),
                course.getDuration(),
                course.getPrice(),
                categoryIdVal,
                categoryName,
                instructorIdVal,
                instructorUsername,
                instructorName,
                lessonCount);
    }
}
