package com.example.library.interceptor;

import com.example.library.annotation.RequireAdmin;
import com.example.library.common.JwtUtil;
import com.example.library.common.Result;
import com.example.library.entity.SysUser;
import com.example.library.service.SysUserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * JWT 登录校验与管理员权限校验拦截器
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String CURRENT_USER_ATTRIBUTE = "currentUser";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtUtil jwtUtil;
    private final SysUserService sysUserService;
    private final ObjectMapper objectMapper;

    public AuthInterceptor(JwtUtil jwtUtil, SysUserService sysUserService, ObjectMapper objectMapper) {
        this.jwtUtil = jwtUtil;
        this.sysUserService = sysUserService;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // CORS 预检请求不携带 Token，直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
            writeError(response, 401, "未登录或登录已过期");
            return false;
        }

        String token = authorization.substring(BEARER_PREFIX.length()).trim();
        SysUser user;
        try {
            Long userId = jwtUtil.getUserIdFromToken(token);
            user = sysUserService.getById(userId);
        } catch (JwtException | IllegalArgumentException e) {
            writeError(response, 401, "未登录或登录已过期");
            return false;
        }

        if (user == null) {
            writeError(response, 401, "用户不存在，请重新登录");
            return false;
        }

        request.setAttribute(CURRENT_USER_ATTRIBUTE, user);

        // 管理员权限校验：角色取自数据库，不信任前端传入的任何角色参数
        if (handler instanceof HandlerMethod handlerMethod) {
            RequireAdmin requireAdmin = handlerMethod.getMethodAnnotation(RequireAdmin.class);
            if (requireAdmin == null) {
                requireAdmin = handlerMethod.getBeanType().getAnnotation(RequireAdmin.class);
            }
            if (requireAdmin != null && !"ADMIN".equals(user.getRole())) {
                writeError(response, 403, "无权限访问，仅管理员可操作");
                return false;
            }
        }
        return true;
    }

    private void writeError(HttpServletResponse response, int code, String message) throws IOException {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(code, message)));
    }
}
