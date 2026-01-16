package com.backend_erp_template.pojo.dto.request;

import lombok.Data;

@Data
public class UserCreateDort {
    private String nickName;
    private String username;
    private String password;
    private String avatarUrl;
    private Integer permission;
}
