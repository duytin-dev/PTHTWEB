package com.ntt.dto.response;

import java.math.BigDecimal;

import com.ntt.pojo.Course;

import lombok.Getter;

@Getter
public class CourseResponse {

    private Long id;
    private String subject;
    private String description;
    private String image;
    private String video;
    private Integer duration;
    private BigDecimal price;
    private boolean active;
    private Long categoryId;
    private String categoryName;
    private Long instructorId;
    private String instructorUsername;
    private String instructorName;

    public CourseResponse(
            Long id,
            String subject,
            String description,
            String image,
            String video,
            Integer duration,
            BigDecimal price,
            boolean active,
            Long categoryId,
            String categoryName,
            Long instructorId,
            String instructorUsername,
            String instructorName) {
        this.id = id;
        this.subject = subject;
        this.description = description;
        this.image = image;
        this.video = video;
        this.duration = duration;
        this.price = price;
        this.active = active;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.instructorId = instructorId;
        this.instructorUsername = instructorUsername;
        this.instructorName = instructorName;
    }

    public static CourseResponse from(Course course) {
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
        return new CourseResponse(
                course.getId(),
                course.getSubject(),
                course.getDescription(),
                course.getImage(),
                course.getVideo(),
                course.getDuration(),
                course.getPrice(),
                Boolean.TRUE.equals(course.getActive()),
                categoryIdVal,
                categoryName,
                instructorIdVal,
                instructorUsername,
                instructorName);
    }
}
