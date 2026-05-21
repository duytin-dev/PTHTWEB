package com.ntt.dto.response;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ntt.pojo.ManageCourse;

import lombok.Getter;

@Getter
public class StudentEnrolledCourseResponse {

    private Long enrollmentId;
    private String status;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Ho_Chi_Minh")
    private Date enrolledAt;

    private CourseResponse course;

    public StudentEnrolledCourseResponse(Long enrollmentId, String status, Date enrolledAt, CourseResponse course) {
        this.enrollmentId = enrollmentId;
        this.status = status;
        this.enrolledAt = enrolledAt;
        this.course = course;
    }

    public static StudentEnrolledCourseResponse from(ManageCourse enrollment) {
        return new StudentEnrolledCourseResponse(
                enrollment.getId(),
                enrollment.getStatus(),
                enrollment.getCreatedDate(),
                CourseResponse.from(enrollment.getCourseId()));
    }
}
