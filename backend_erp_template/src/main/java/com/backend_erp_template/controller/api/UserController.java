package com.backend_erp_template.controller.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.backend_erp_template.pojo.dto.request.UserCreateDort;
import com.backend_erp_template.pojo.dto.request.UserDort;
import com.backend_erp_template.pojo.dto.request.UserPasswordDort;
import com.backend_erp_template.pojo.dto.request.UserUpdateDort;
import com.backend_erp_template.pojo.dto.response.UserInfoDore;
import com.backend_erp_template.pojo.dto.response.UserLoginLogPageDore;
import com.backend_erp_template.pojo.dto.response.UserLoginDore;
import com.backend_erp_template.pojo.dto.response.UserPageDore;
import com.backend_erp_template.pojo.dto.response.common.ApiResponse;
import com.backend_erp_template.permisson.Permission;
import com.backend_erp_template.service.api.UserService;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ApiResponse<UserInfoDore> register(@RequestBody UserDort userDort) {
        UserInfoDore userInfoDore = userService.register(userDort);
        return ApiResponse.success(userInfoDore);
    }

    @PostMapping("/login")
    public ApiResponse<UserLoginDore> login(@RequestBody UserDort userDort) {
        UserLoginDore userLoginDore = userService.login(userDort);
        return ApiResponse.success(userLoginDore);
    }

    @PostMapping("/update-password")
    public ApiResponse<Void> updatePassword(
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestBody UserPasswordDort userPasswordDort) {
        userService.updatePassword(token, userPasswordDort);
        return ApiResponse.success(null);
    }

    @GetMapping("/profile")
    public ApiResponse<UserInfoDore> profile(
            @RequestHeader(value = "Authorization", required = false) String token) {
        UserInfoDore userInfoDore = userService.profile(token);
        return ApiResponse.success(userInfoDore);
    }

    @PostMapping("/users")
    @Permission(6)
    public ApiResponse<UserInfoDore> createUser(@RequestBody UserCreateDort userCreateDort) {
        UserInfoDore userInfoDore = userService.createUser(userCreateDort);
        return ApiResponse.success(userInfoDore);
    }

    @GetMapping("/users/{uuid}")
    @Permission(6)
    public ApiResponse<UserInfoDore> getUser(@PathVariable("uuid") String uuid) {
        UserInfoDore userInfoDore = userService.getUser(uuid);
        return ApiResponse.success(userInfoDore);
    }

    @GetMapping("/users")
    @Permission(6)
    public ApiResponse<UserPageDore> listUsers(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "permission", required = false) Integer permission,
            @RequestParam(value = "startAt", required = false) String startAt,
            @RequestParam(value = "endAt", required = false) String endAt,
            @RequestParam(value = "sortBy", defaultValue = "createdAt") String sortBy,
            @RequestParam(value = "order", defaultValue = "desc") String order) {
        UserPageDore userPageDore = userService.listUsers(
                page,
                size,
                keyword,
                permission,
                startAt,
                endAt,
                sortBy,
                order);
        return ApiResponse.success(userPageDore);
    }

    @PostMapping("/users/{uuid}/update")
    @Permission(6)
    public ApiResponse<UserInfoDore> updateUser(
            @PathVariable("uuid") String uuid,
            @RequestBody UserUpdateDort userUpdateDort) {
        UserInfoDore userInfoDore = userService.updateUser(uuid, userUpdateDort);
        return ApiResponse.success(userInfoDore);
    }

    @PostMapping("/users/{uuid}/delete")
    @Permission(6)
    public ApiResponse<Void> deleteUser(@PathVariable("uuid") String uuid) {
        userService.deleteUser(uuid);
        return ApiResponse.success(null);
    }

    @GetMapping("/login-logs")
    @Permission(6)
    public ApiResponse<UserLoginLogPageDore> listLoginLogs(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "uuid", required = false) String uuid,
            @RequestParam(value = "loginSource", required = false) String loginSource,
            @RequestParam(value = "startAt", required = false) String startAt,
            @RequestParam(value = "endAt", required = false) String endAt,
            @RequestParam(value = "sortBy", defaultValue = "loginAt") String sortBy,
            @RequestParam(value = "order", defaultValue = "desc") String order) {
        UserLoginLogPageDore pageDore = userService.listLoginLogs(
                page,
                size,
                uuid,
                loginSource,
                startAt,
                endAt,
                sortBy,
                order);
        return ApiResponse.success(pageDore);
    }
}
