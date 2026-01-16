package com.backend_erp_template.pojo.dto.request;

import lombok.Data;

@Data
public class UserPasswordDort {
    private String oldPassword;
    private String newPassword;
}
