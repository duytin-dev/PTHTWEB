package com.ntt.dto.response;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ntt.pojo.User;

import lombok.Getter;

@Getter
public class UserResponse {

    private Long id;
    private String username;
    private String email;
    private String role;
    private String avatar;
    private Boolean verified;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", timezone = "Asia/Ho_Chi_Minh")
    private Date createdAt;

    private boolean active;

    public UserResponse(
            Long id,
            String username,
            String email,
            String role,
            String avatar,
            Date createdAt,
            boolean active,
            Boolean verified) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
        this.avatar = avatar;
        this.createdAt = createdAt;
        this.active = active;
        this.verified = verified;
    }

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getAvatar(),
                user.getCreatedDate(),
                Boolean.TRUE.equals(user.getActive()),
                user.getIsVerified());
    }
}
