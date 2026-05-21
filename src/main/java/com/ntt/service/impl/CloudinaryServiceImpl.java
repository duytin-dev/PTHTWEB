package com.ntt.service.impl;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.ntt.service.CloudinaryService;

@Service
public class CloudinaryServiceImpl implements CloudinaryService {

    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");

    private static final Set<String> ALLOWED_VIDEO_TYPES =
            Set.of("video/mp4", "video/webm", "video/quicktime", "video/x-msvideo");

    @Autowired
    private Cloudinary cloudinary;

    @Override
    public String uploadAvatar(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Avatar là bắt buộc");
        }
        return upload(file, "avatars", "image", ALLOWED_IMAGE_TYPES);
    }

    @Override
    public String uploadCourseImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File ảnh khóa học không hợp lệ");
        }
        return upload(file, "courses/images", "image", ALLOWED_IMAGE_TYPES);
    }

    @Override
    public String uploadCourseVideo(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File video khóa học không hợp lệ");
        }
        return upload(file, "courses/videos", "video", ALLOWED_VIDEO_TYPES);
    }

    @Override
    public String uploadLessonImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File ảnh bài học không hợp lệ");
        }
        return upload(file, "lessons/images", "image", ALLOWED_IMAGE_TYPES);
    }

    @Override
    public String uploadLessonVideo(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File video bài học không hợp lệ");
        }
        return upload(file, "lessons/videos", "video", ALLOWED_VIDEO_TYPES);
    }

    private String upload(MultipartFile file, String folder, String resourceType, Set<String> allowedContentTypes) {
        String contentType = file.getContentType();
        if (contentType == null || !allowedContentTypes.contains(contentType)) {
            throw new IllegalArgumentException("Định dạng file không được hỗ trợ: " + contentType);
        }

        try {
            String publicId = folder + "/" + UUID.randomUUID();
            @SuppressWarnings("unchecked")
            Map<String, Object> result = cloudinary
                    .uploader()
                    .upload(
                            file.getBytes(),
                            ObjectUtils.asMap(
                                    "public_id",
                                    publicId,
                                    "folder",
                                    "course-app",
                                    "resource_type",
                                    resourceType,
                                    "overwrite",
                                    true));
            Object url = result.get("secure_url");
            if (url == null) {
                url = result.get("url");
            }
            if (url == null) {
                throw new IllegalStateException("Cloudinary không trả về URL");
            }
            return url.toString();
        } catch (IOException e) {
            throw new IllegalStateException("Không thể upload file: " + e.getMessage(), e);
        }
    }
}
