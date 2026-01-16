package com.backend_erp_template.pojo.dto.response;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class UserListItemDore {
    private String uuid;
    private String nickName;
    private String username;
    private String avatarUrl;
    private Integer permission;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastLoginAt;
    private String lastLoginSource;
}
