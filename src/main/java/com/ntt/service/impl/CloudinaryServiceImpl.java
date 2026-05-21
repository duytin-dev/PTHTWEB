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

    private static final Set<String> ALLOWED_CONTENT_TYPES =
            Set.of("image/jpeg", "image/png", "image/webp", "image/gif");

    @Autowired
    private Cloudinary cloudinary;

    @Override
    public String uploadAvatar(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Avatar là bắt buộc");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Avatar phải là file ảnh (jpeg, png, webp, gif)");
        }

        try {
            String publicId = "avatars/" + UUID.randomUUID();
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
                                    "image",
                                    "overwrite",
                                    true));
            Object url = result.get("secure_url");
            if (url == null) {
                url = result.get("url");
            }
            if (url == null) {
                throw new IllegalStateException("Cloudinary không trả về URL ảnh");
            }
            return url.toString();
        } catch (IOException e) {
            throw new IllegalStateException("Không thể upload avatar: " + e.getMessage(), e);
        }
    }
}
