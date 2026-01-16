package com.backend_erp_template.service.api.impl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import org.springframework.stereotype.Service;

import com.backend_erp_template.converter.ToDore;
import com.backend_erp_template.converter.ToEntity;
import com.backend_erp_template.exception.BizException;
import com.backend_erp_template.exception.ErrorCode;
import com.backend_erp_template.mapper.api.UserMapper;
import com.backend_erp_template.pojo.dto.request.UserCreateDort;
import com.backend_erp_template.pojo.dto.request.UserDort;
import com.backend_erp_template.pojo.dto.request.UserPasswordDort;
import com.backend_erp_template.pojo.dto.request.UserUpdateDort;
import com.backend_erp_template.pojo.dto.response.UserInfoDore;
import com.backend_erp_template.pojo.dto.response.UserLoginLogPageDore;
import com.backend_erp_template.pojo.dto.response.UserLoginDore;
import com.backend_erp_template.pojo.dto.response.UserPageDore;
import com.backend_erp_template.pojo.entity.User;
import com.backend_erp_template.security.HashService;
import com.backend_erp_template.security.JwtTokenService;
import com.backend_erp_template.service.api.UserService;
import com.backend_erp_template.util.ShortUuidGenerator;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final HashService hashService;
    private final JwtTokenService jwtTokenService;

    public UserServiceImpl(UserMapper userMapper, JwtTokenService jwtTokenService, HashService hashService) {
        this.userMapper = userMapper;
        this.hashService = hashService;
        this.jwtTokenService = jwtTokenService;
    }

    @Override
    public UserInfoDore register(UserDort userDort) {
        if (userDort == null) {
            throw new BizException(ErrorCode.BAD_REQUEST, "注册参数不能为空");
        }
        if (userDort.getNickName() == null || userDort.getNickName().isBlank()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "昵称不能为空");
        }
        if (userDort.getUsername() == null || userDort.getUsername().isBlank()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "账号不能为空");
        }
        if (userMapper.countByUsername(userDort.getUsername()) > 0) {
            throw new BizException(ErrorCode.BAD_REQUEST, "该账号已被注册");
        }
        if (userDort.getPassword() == null || userDort.getPassword().isBlank()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "密码不能为空");
        }
        User user = ToEntity.toUser(userDort);
        user.setPassword(hashService.hashPassword(user.getPassword()));
        user.setUuid(ShortUuidGenerator.next());
        user.setPermission(1);
        LocalDateTime now = LocalDateTime.now();
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        int inserted = userMapper.insert(user);
        if (inserted != 1) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "创建用户失败");
        }
        return ToDore.toUserInfoDore(user);
    }

    @Override
    public UserLoginDore login(UserDort userDort) {
        if (userDort == null) {
            throw new BizException(ErrorCode.BAD_REQUEST, "登录参数不能为空");
        }
        if (userDort.getUsername() == null || userDort.getUsername().isBlank()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "账号不能为空");
        }
        if (userDort.getPassword() == null || userDort.getPassword().isBlank()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "密码不能为空");
        }
        User user = userMapper.findByUsername(userDort.getUsername());
        if (user == null || !hashService.matches(userDort.getPassword(), user.getPassword())) {
            throw new BizException(ErrorCode.BAD_AUTHORIZED, "账号或密码错误");
        }
        LocalDateTime now = LocalDateTime.now();
        user.setLastLoginAt(now);
        user.setLastLoginSource("PASSWORD");
        user.setUpdatedAt(now);
        int updated = userMapper.updateLoginMeta(user);
        if (updated != 1) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "更新登录信息失败");
        }
        int insertedLog = userMapper.insertLoginLog(user.getUuid(), user.getLastLoginSource());
        if (insertedLog != 1) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "新增登录日志失败");
        }
        String token = jwtTokenService.generateToken(user.getUuid());
        return ToDore.toUserLoginDore(user, token);
    }

    @Override
    public UserInfoDore profile(String token) {
        if (token == null || token.isBlank()) {
            throw new BizException(ErrorCode.BAD_AUTHORIZED, "token不能为空");
        }
        JwtTokenService.JwtTokenPayload payload;
        try {
            payload = jwtTokenService.parseToken(token);
        } catch (RuntimeException ex) {
            throw new BizException(ErrorCode.BAD_AUTHORIZED, "token无效");
        }
        String uuid = payload.getUuid();
        if (uuid == null || uuid.isBlank()) {
            throw new BizException(ErrorCode.BAD_AUTHORIZED, "token无效");
        }
        User user = userMapper.findByUuid(uuid);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND, "用户不存在");
        }
        return ToDore.toUserInfoDore(user);
    }

    @Override
    public void updatePassword(String token, UserPasswordDort userPasswordDort) {
        if (token == null || token.isBlank()) {
            throw new BizException(ErrorCode.BAD_AUTHORIZED, "token不能为空");
        }
        if (userPasswordDort == null) {
            throw new BizException(ErrorCode.BAD_REQUEST, "密码参数不能为空");
        }
        if (userPasswordDort.getOldPassword() == null || userPasswordDort.getOldPassword().isBlank()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "原密码不能为空");
        }
        if (userPasswordDort.getNewPassword() == null || userPasswordDort.getNewPassword().isBlank()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "新密码不能为空");
        }
        JwtTokenService.JwtTokenPayload payload;
        try {
            payload = jwtTokenService.parseToken(token);
        } catch (RuntimeException ex) {
            throw new BizException(ErrorCode.BAD_AUTHORIZED, "token无效");
        }
        String uuid = payload.getUuid();
        if (uuid == null || uuid.isBlank()) {
            throw new BizException(ErrorCode.BAD_AUTHORIZED, "token无效");
        }
        User user = userMapper.findByUuid(uuid);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND, "用户不存在");
        }
        if (!hashService.matches(userPasswordDort.getOldPassword(), user.getPassword())) {
            throw new BizException(ErrorCode.BAD_AUTHORIZED, "原密码错误");
        }
        user.setPassword(hashService.hashPassword(userPasswordDort.getNewPassword()));
        user.setUpdatedAt(LocalDateTime.now());
        int updated = userMapper.updatePassword(user);
        if (updated != 1) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "更新密码失败");
        }
    }

    @Override
    public UserInfoDore createUser(UserCreateDort userCreateDort) {
        if (userCreateDort == null) {
            throw new BizException(ErrorCode.BAD_REQUEST, "user payload is required");
        }
        if (userCreateDort.getNickName() == null || userCreateDort.getNickName().isBlank()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "nickName is required");
        }
        if (userCreateDort.getUsername() == null || userCreateDort.getUsername().isBlank()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "username is required");
        }
        if (userCreateDort.getPassword() == null || userCreateDort.getPassword().isBlank()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "password is required");
        }
        if (userMapper.countByUsername(userCreateDort.getUsername()) > 0) {
            throw new BizException(ErrorCode.BAD_REQUEST, "username already exists");
        }
        User user = new User();
        user.setNickName(userCreateDort.getNickName());
        user.setUsername(userCreateDort.getUsername());
        user.setPassword(hashService.hashPassword(userCreateDort.getPassword()));
        user.setAvatarUrl(userCreateDort.getAvatarUrl());
        user.setPermission(userCreateDort.getPermission() == null ? 1 : userCreateDort.getPermission());
        user.setUuid(ShortUuidGenerator.next());
        LocalDateTime now = LocalDateTime.now();
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        int inserted = userMapper.insert(user);
        if (inserted != 1) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "create user failed");
        }
        return ToDore.toUserInfoDore(user);
    }

    @Override
    public UserInfoDore getUser(String uuid) {
        if (uuid == null || uuid.isBlank()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "uuid is required");
        }
        User user = userMapper.findByUuid(uuid);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND, "user not found");
        }
        return ToDore.toUserInfoDore(user);
    }

    @Override
    public UserInfoDore updateUser(String uuid, UserUpdateDort userUpdateDort) {
        if (uuid == null || uuid.isBlank()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "uuid is required");
        }
        if (userUpdateDort == null) {
            throw new BizException(ErrorCode.BAD_REQUEST, "user payload is required");
        }
        boolean hasUpdate = userUpdateDort.getNickName() != null
                || userUpdateDort.getUsername() != null
                || userUpdateDort.getPassword() != null
                || userUpdateDort.getAvatarUrl() != null
                || userUpdateDort.getPermission() != null;
        if (!hasUpdate) {
            throw new BizException(ErrorCode.BAD_REQUEST, "no fields to update");
        }
        if (userUpdateDort.getNickName() != null && userUpdateDort.getNickName().isBlank()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "nickName is required");
        }
        if (userUpdateDort.getUsername() != null && userUpdateDort.getUsername().isBlank()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "username is required");
        }
        if (userUpdateDort.getPassword() != null && userUpdateDort.getPassword().isBlank()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "password is required");
        }
        User existing = userMapper.findByUuid(uuid);
        if (existing == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND, "user not found");
        }
        if (userUpdateDort.getUsername() != null
                && !userUpdateDort.getUsername().equals(existing.getUsername())
                && userMapper.countByUsername(userUpdateDort.getUsername()) > 0) {
            throw new BizException(ErrorCode.BAD_REQUEST, "username already exists");
        }
        User user = new User();
        user.setUuid(uuid);
        user.setNickName(userUpdateDort.getNickName());
        user.setUsername(userUpdateDort.getUsername());
        if (userUpdateDort.getPassword() != null) {
            user.setPassword(hashService.hashPassword(userUpdateDort.getPassword()));
        }
        user.setAvatarUrl(userUpdateDort.getAvatarUrl());
        user.setPermission(userUpdateDort.getPermission());
        user.setUpdatedAt(LocalDateTime.now());
        int updated = userMapper.updateByUuid(user);
        if (updated != 1) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "update user failed");
        }
        if (userUpdateDort.getNickName() != null) {
            existing.setNickName(userUpdateDort.getNickName());
        }
        if (userUpdateDort.getUsername() != null) {
            existing.setUsername(userUpdateDort.getUsername());
        }
        if (userUpdateDort.getAvatarUrl() != null) {
            existing.setAvatarUrl(userUpdateDort.getAvatarUrl());
        }
        return ToDore.toUserInfoDore(existing);
    }

    @Override
    public void deleteUser(String uuid) {
        if (uuid == null || uuid.isBlank()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "uuid is required");
        }
        int deleted = userMapper.deleteByUuid(uuid);
        if (deleted != 1) {
            throw new BizException(ErrorCode.USER_NOT_FOUND, "user not found");
        }
    }

    @Override
    public UserPageDore listUsers(
            int page,
            int size,
            String keyword,
            Integer permission,
            String startAt,
            String endAt,
            String sortBy,
            String order) {
        if (page < 1) {
            throw new BizException(ErrorCode.BAD_REQUEST, "page must be >= 1");
        }
        if (size < 1) {
            throw new BizException(ErrorCode.BAD_REQUEST, "size must be >= 1");
        }
        int safeSize = Math.min(size, 100);
        int offset = (page - 1) * safeSize;
        LocalDateTime startAtValue = parseDateTime(startAt, "startAt");
        LocalDateTime endAtValue = parseDateTime(endAt, "endAt");
        String keywordLike = keyword == null || keyword.isBlank() ? null : "%" + keyword.trim() + "%";
        SortSpec sortSpec = resolveSort(sortBy, order);
        long total = userMapper.countUsers(keywordLike, permission, startAtValue, endAtValue);
        var users = userMapper.listUsers(
                keywordLike,
                permission,
                startAtValue,
                endAtValue,
                sortSpec.column(),
                sortSpec.order(),
                offset,
                safeSize);
        var items = users.stream().map(ToDore::toUserListItemDore).toList();
        UserPageDore dore = new UserPageDore();
        dore.setPage(page);
        dore.setSize(safeSize);
        dore.setTotal(total);
        dore.setItems(items);
        return dore;
    }

    @Override
    public UserLoginLogPageDore listLoginLogs(
            int page,
            int size,
            String uuid,
            String loginSource,
            String startAt,
            String endAt,
            String sortBy,
            String order) {
        if (page < 1) {
            throw new BizException(ErrorCode.BAD_REQUEST, "page must be >= 1");
        }
        if (size < 1) {
            throw new BizException(ErrorCode.BAD_REQUEST, "size must be >= 1");
        }
        int safeSize = Math.min(size, 100);
        int offset = (page - 1) * safeSize;
        LocalDateTime startAtValue = parseDateTime(startAt, "startAt");
        LocalDateTime endAtValue = parseDateTime(endAt, "endAt");
        String uuidValue = uuid == null || uuid.isBlank() ? null : uuid.trim();
        String loginSourceValue = loginSource == null || loginSource.isBlank() ? null : loginSource.trim();
        SortSpec sortSpec = resolveLoginLogSort(sortBy, order);
        long total = userMapper.countLoginLogs(uuidValue, loginSourceValue, startAtValue, endAtValue);
        var logs = userMapper.listLoginLogs(
                uuidValue,
                loginSourceValue,
                startAtValue,
                endAtValue,
                sortSpec.column(),
                sortSpec.order(),
                offset,
                safeSize);
        var items = logs.stream().map(ToDore::toUserLoginLogItemDore).toList();
        UserLoginLogPageDore dore = new UserLoginLogPageDore();
        dore.setPage(page);
        dore.setSize(safeSize);
        dore.setTotal(total);
        dore.setItems(items);
        return dore;
    }

    private LocalDateTime parseDateTime(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(value.trim(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (DateTimeParseException ex) {
            throw new BizException(ErrorCode.BAD_REQUEST, fieldName + " must be ISO_LOCAL_DATE_TIME");
        }
    }

    private SortSpec resolveSort(String sortBy, String order) {
        String sortKey = sortBy == null ? "" : sortBy.trim().toLowerCase();
        String column = switch (sortKey) {
            case "id" -> "id";
            case "username" -> "username";
            case "createdat", "created_at" -> "created_at";
            default -> "created_at";
        };
        String orderKey = order == null ? "" : order.trim().toLowerCase();
        String sortOrder = "asc".equals(orderKey) ? "ASC" : "DESC";
        return new SortSpec(column, sortOrder);
    }

    private SortSpec resolveLoginLogSort(String sortBy, String order) {
        String sortKey = sortBy == null ? "" : sortBy.trim().toLowerCase();
        String column = switch (sortKey) {
            case "id" -> "l.id";
            case "uuid" -> "l.uuid";
            case "loginsource", "login_source" -> "l.login_source";
            case "loginat", "login_at" -> "l.login_at";
            default -> "l.login_at";
        };
        String orderKey = order == null ? "" : order.trim().toLowerCase();
        String sortOrder = "asc".equals(orderKey) ? "ASC" : "DESC";
        return new SortSpec(column, sortOrder);
    }

    private static final class SortSpec {
        private final String column;
        private final String order;

        private SortSpec(String column, String order) {
            this.column = column;
            this.order = order;
        }

        public String column() {
            return column;
        }

        public String order() {
            return order;
        }
    }
}
