package com.backend_erp_template.pojo.entity;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class UserLoginLog {
    private Long id;
    private String uuid;
    private String nickName;
    private String username;
    private String avatarUrl;
    private LocalDateTime loginAt;
    private String loginSource;
}
