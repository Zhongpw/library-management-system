package com.example.library.controller;

import com.example.library.common.Result;
import com.example.library.dto.LoginRequest;
import com.example.library.entity.SysUser;
import com.example.library.interceptor.AuthInterceptor;
import com.example.library.service.AuthService;
import com.example.library.vo.LoginVO;
import com.example.library.vo.UserInfoVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口：登录与当前用户信息查询
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    @GetMapping("/me")
    public Result<UserInfoVO> me(@RequestAttribute(AuthInterceptor.CURRENT_USER_ATTRIBUTE) SysUser user) {
        return Result.success(authService.getCurrentUserInfo(user));
    }
}
