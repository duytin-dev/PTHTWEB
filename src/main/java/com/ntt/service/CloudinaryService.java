package com.ntt.service;

import org.springframework.web.multipart.MultipartFile;

public interface CloudinaryService {

    String uploadAvatar(MultipartFile file);

    String uploadCourseImage(MultipartFile file);

    String uploadCourseVideo(MultipartFile file);

    String uploadLessonImage(MultipartFile file);

    String uploadLessonVideo(MultipartFile file);
}
