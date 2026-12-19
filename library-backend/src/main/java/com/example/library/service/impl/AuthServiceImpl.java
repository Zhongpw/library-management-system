package com.example.library.service.impl;

import com.example.library.common.BusinessException;
import com.example.library.common.JwtUtil;
import com.example.library.dto.LoginRequest;
import com.example.library.entity.SysUser;
import com.example.library.service.AuthService;
import com.example.library.service.SysUserService;
import com.example.library.vo.LoginVO;
import com.example.library.vo.UserInfoVO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final SysUserService sysUserService;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(SysUserService sysUserService,
                           BCryptPasswordEncoder passwordEncoder,
                           JwtUtil jwtUtil) {
        this.sysUserService = sysUserService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public LoginVO login(LoginRequest request) {
        SysUser user = sysUserService.getByUsername(request.getUsername().trim());
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        String token = jwtUtil.generateToken(user);
        return new LoginVO(token, "Bearer", jwtUtil.getExpiration(), UserInfoVO.from(user));
    }

    @Override
    public UserInfoVO getCurrentUserInfo(SysUser user) {
        return UserInfoVO.from(user);
    }
}
