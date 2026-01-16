package com.backend_erp_template.permisson;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import com.backend_erp_template.exception.BizException;
import com.backend_erp_template.exception.ErrorCode;
import com.backend_erp_template.mapper.api.UserMapper;
import com.backend_erp_template.pojo.entity.User;
import com.backend_erp_template.security.JwtTokenService;

@Component
public class PermissionInterceptor implements HandlerInterceptor {

    private final JwtTokenService jwtTokenService;
    private final UserMapper userMapper;

    public PermissionInterceptor(JwtTokenService jwtTokenService, UserMapper userMapper) {
        this.jwtTokenService = jwtTokenService;
        this.userMapper = userMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Integer requiredPermission = resolveRequiredPermission(handlerMethod);
        if (requiredPermission == null) {
            return true;
        }
        String token = normalizeToken(request.getHeader("Authorization"));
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
        Integer permission = user.getPermission();
        if (permission == null || permission < requiredPermission) {
            throw new BizException(ErrorCode.FORBIDDEN, "权限不够");
        }
        return true;
    }

    private Integer resolveRequiredPermission(HandlerMethod handlerMethod) {
        Permission methodPermission = handlerMethod.getMethodAnnotation(Permission.class);
        if (methodPermission != null) {
            return methodPermission.value();
        }
        Permission classPermission = handlerMethod.getBeanType().getAnnotation(Permission.class);
        if (classPermission != null) {
            return classPermission.value();
        }
        return null;
    }

    private String normalizeToken(String token) {
        if (token == null) {
            return null;
        }
        String value = token.trim();
        if (value.length() >= 7 && value.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return value.substring(7).trim();
        }
        return value;
    }
}
