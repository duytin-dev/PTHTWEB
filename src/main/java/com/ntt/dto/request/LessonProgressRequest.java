package com.ntt.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LessonProgressRequest {

    @NotBlank(message = "Trạng thái không được để trống")
    @Pattern(regexp = "(?i)IN_PROGRESS|COMPLETED", message = "Status phải là IN_PROGRESS hoặc COMPLETED")
    private String status;
}
