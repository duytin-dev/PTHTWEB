package com.ntt.dto.response;

import lombok.Getter;

@Getter
public class StudentProgressSummaryResponse {

    private Long studentId;
    private String username;
    private String firstName;
    private String lastName;
    private int totalLessons;
    private int completedLessons;
    private int progressPercent;

    public StudentProgressSummaryResponse(
            Long studentId,
            String username,
            String firstName,
            String lastName,
            int totalLessons,
            int completedLessons,
            int progressPercent) {
        this.studentId = studentId;
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.totalLessons = totalLessons;
        this.completedLessons = completedLessons;
        this.progressPercent = progressPercent;
    }
}
