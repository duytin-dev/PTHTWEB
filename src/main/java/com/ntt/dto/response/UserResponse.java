package com.ntt.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

public class UserResponse {
    private Long id ;
    private String username;
    private String email;
    private String role;
    private String avatar;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", timezone = "Asia/Ho_Chi_Minh")
    private Date createdAt;


    public UserResponse(Long id, String username, String email, String role, String avatar, Date createdAt) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
        this.avatar = avatar;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getAvatar() {
        return avatar;
    }

    public Date getCreatedAt() {
        return createdAt;
    }
}
