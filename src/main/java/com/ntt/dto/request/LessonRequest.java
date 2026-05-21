package com.ntt.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import org.springframework.web.multipart.MultipartFile;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LessonRequest {

    @NotBlank(message = "Tiêu đề bài học không được để trống")
    private String subject;

    /** Mô tả text; có thể bỏ trống nếu có video. */
    private String content;

    /** Ảnh bài học (form-data, part name {@code image}). */
    private MultipartFile image;

    /** Video bài học (form-data, part name {@code video}). */
    private MultipartFile video;

    @NotNull(message = "Thứ tự bài học là bắt buộc")
    @Min(value = 1, message = "Thứ tự bài học phải >= 1")
    private Integer lessonOrder;

    private Boolean active;
}
