package com.ntt.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.web.multipart.MultipartFile;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourseRequest {

    @NotBlank(message = "Tên khóa học không được để trống")
    @Size(max = 255, message = "Tên khóa học tối đa 255 ký tự")
    private String subject;

    @NotBlank(message = "Mô tả không được để trống")
    private String description;

    /** Ảnh bìa khóa học (form-data, part name {@code image}). */
    private MultipartFile image;

    /** Video giới thiệu khóa học (form-data, part name {@code video}). */
    private MultipartFile video;

    @Min(value = 1, message = "Thời lượng phải >= 1")
    private Integer duration;

    @DecimalMin(value = "0", message = "Học phí không được âm")
    private BigDecimal price;

    @NotNull(message = "categoryId là bắt buộc")
    private Long categoryId;

    private Boolean active;
}
