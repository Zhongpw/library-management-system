package com.example.library.vo;

/**
 * 登录成功返回结构
 */
public class LoginVO {

    private String token;
    private String tokenType;
    private long expiresIn;
    private UserInfoVO user;

    public LoginVO() {
    }

    public LoginVO(String token, String tokenType, long expiresIn, UserInfoVO user) {
        this.token = token;
        this.tokenType = tokenType;
        this.expiresIn = expiresIn;
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public UserInfoVO getUser() {
        return user;
    }

    public void setUser(UserInfoVO user) {
        this.user = user;
    }
}
