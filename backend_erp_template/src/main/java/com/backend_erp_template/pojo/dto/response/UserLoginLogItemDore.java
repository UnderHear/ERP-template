package com.backend_erp_template.pojo.dto.response;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class UserLoginLogItemDore {
    private Long id;
    private String uuid;
    private String nickName;
    private String username;
    private String avatarUrl;
    private LocalDateTime loginAt;
    private String loginSource;
}
