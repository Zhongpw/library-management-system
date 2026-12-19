package com.example.library.service;

import com.example.library.dto.LoginRequest;
import com.example.library.entity.SysUser;
import com.example.library.vo.LoginVO;
import com.example.library.vo.UserInfoVO;

public interface AuthService {

    LoginVO login(LoginRequest request);

    UserInfoVO getCurrentUserInfo(SysUser user);
}
