package com.backend_erp_template.pojo.dto.response;

import lombok.Data;

@Data
public class UserLoginDore {
    private String token;
    private UserInfoDore userInfo;
}
