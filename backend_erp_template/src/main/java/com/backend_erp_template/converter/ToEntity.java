package com.backend_erp_template.converter;

import com.backend_erp_template.pojo.dto.request.UserDort;
import com.backend_erp_template.pojo.entity.User;

public final class ToEntity {

    private ToEntity() {
    }

    public static User toUser(UserDort userDort) {
        if (userDort == null) {
            throw new IllegalArgumentException("userDort is required");
        }
        User user = new User();
        user.setNickName(userDort.getNickName());
        user.setUsername(userDort.getUsername());
        user.setPassword(userDort.getPassword());
        user.setLastLoginSource("PASSWORD");
        return user;
    }
}
