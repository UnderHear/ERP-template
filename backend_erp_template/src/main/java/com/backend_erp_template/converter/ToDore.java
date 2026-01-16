package com.backend_erp_template.converter;

import com.backend_erp_template.pojo.dto.response.UserInfoDore;
import com.backend_erp_template.pojo.dto.response.UserLoginLogItemDore;
import com.backend_erp_template.pojo.dto.response.UserListItemDore;
import com.backend_erp_template.pojo.dto.response.UserLoginDore;
import com.backend_erp_template.pojo.entity.User;
import com.backend_erp_template.pojo.entity.UserLoginLog;

public final class ToDore {

    private ToDore() {
    }

    public static UserInfoDore toUserInfoDore(User user) {
        if (user == null) {
            throw new IllegalArgumentException("user is required");
        }
        UserInfoDore dore = new UserInfoDore();
        dore.setUuid(user.getUuid());
        dore.setNickName(user.getNickName());
        dore.setUsername(user.getUsername());
        dore.setAvatarUrl(user.getAvatarUrl());
        return dore;
    }

    public static UserListItemDore toUserListItemDore(User user) {
        if (user == null) {
            throw new IllegalArgumentException("user is required");
        }
        UserListItemDore dore = new UserListItemDore();
        dore.setUuid(user.getUuid());
        dore.setNickName(user.getNickName());
        dore.setUsername(user.getUsername());
        dore.setAvatarUrl(user.getAvatarUrl());
        dore.setPermission(user.getPermission());
        dore.setCreatedAt(user.getCreatedAt());
        dore.setUpdatedAt(user.getUpdatedAt());
        dore.setLastLoginAt(user.getLastLoginAt());
        dore.setLastLoginSource(user.getLastLoginSource());
        return dore;
    }

    public static UserLoginDore toUserLoginDore(User user, String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("token is required");
        }
        UserLoginDore dore = new UserLoginDore();
        dore.setToken(token);
        dore.setUserInfo(toUserInfoDore(user));
        return dore;
    }

    public static UserLoginLogItemDore toUserLoginLogItemDore(UserLoginLog log) {
        if (log == null) {
            throw new IllegalArgumentException("log is required");
        }
        UserLoginLogItemDore dore = new UserLoginLogItemDore();
        dore.setId(log.getId());
        dore.setUuid(log.getUuid());
        dore.setNickName(log.getNickName());
        dore.setUsername(log.getUsername());
        dore.setAvatarUrl(log.getAvatarUrl());
        dore.setLoginAt(log.getLoginAt());
        dore.setLoginSource(log.getLoginSource());
        return dore;
    }
}
