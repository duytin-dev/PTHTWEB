package com.ntt.dto.response;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ntt.pojo.ManageCourse;

import lombok.Getter;

@Getter
public class CourseStudentResponse {

    private Long enrollmentId;
    private String status;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Ho_Chi_Minh")
    private Date enrolledAt;

    private Long studentId;
    private String username;
    private String email;
    private String firstName;
    private String lastName;

    public CourseStudentResponse(
            Long enrollmentId,
            String status,
            Date enrolledAt,
            Long studentId,
            String username,
            String email,
            String firstName,
            String lastName) {
        this.enrollmentId = enrollmentId;
        this.status = status;
        this.enrolledAt = enrolledAt;
        this.studentId = studentId;
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public static CourseStudentResponse from(ManageCourse enrollment) {
        var student = enrollment.getStudentId();
        return new CourseStudentResponse(
                enrollment.getId(),
                enrollment.getStatus(),
                enrollment.getCreatedDate(),
                student.getId(),
                student.getUsername(),
                student.getEmail(),
                student.getFirstName(),
                student.getLastName());
    }
}
