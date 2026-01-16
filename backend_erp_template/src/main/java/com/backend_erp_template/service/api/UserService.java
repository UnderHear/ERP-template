package com.backend_erp_template.service.api;

import com.backend_erp_template.pojo.dto.request.UserDort;
import com.backend_erp_template.pojo.dto.request.UserCreateDort;
import com.backend_erp_template.pojo.dto.request.UserPasswordDort;
import com.backend_erp_template.pojo.dto.request.UserUpdateDort;
import com.backend_erp_template.pojo.dto.response.UserInfoDore;
import com.backend_erp_template.pojo.dto.response.UserLoginLogPageDore;
import com.backend_erp_template.pojo.dto.response.UserLoginDore;
import com.backend_erp_template.pojo.dto.response.UserPageDore;

public interface UserService {

    UserInfoDore register(UserDort userDort);

    UserLoginDore login(UserDort userDort);

    UserInfoDore profile(String token);

    void updatePassword(String token, UserPasswordDort userPasswordDort);

    UserInfoDore createUser(UserCreateDort userCreateDort);

    UserInfoDore getUser(String uuid);

    UserInfoDore updateUser(String uuid, UserUpdateDort userUpdateDort);

    void deleteUser(String uuid);

    UserPageDore listUsers(
            int page,
            int size,
            String keyword,
            Integer permission,
            String startAt,
            String endAt,
            String sortBy,
            String order);

    UserLoginLogPageDore listLoginLogs(
            int page,
            int size,
            String uuid,
            String loginSource,
            String startAt,
            String endAt,
            String sortBy,
            String order);
}
