package com.backend_erp_template.pojo.entity;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class User {
    private Long id;
    private String uuid;
    private String nickName;
    private String username;
    private String password;
    private String avatarUrl;
    private Integer permission;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastLoginAt;
    private String lastLoginSource;
}

