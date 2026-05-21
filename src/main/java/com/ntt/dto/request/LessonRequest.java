package com.ntt.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LessonRequest {

    @NotBlank(message = "Tiêu đề bài học không được để trống")
    private String subject;

    @NotBlank(message = "Nội dung không được để trống")
    private String content;

    private String image;

    private String video;

    @NotNull(message = "Thứ tự bài học là bắt buộc")
    @Min(value = 1, message = "Thứ tự bài học phải >= 1")
    private Integer lessonOrder;

    private Boolean active;
}
