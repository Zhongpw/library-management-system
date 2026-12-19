package com.example.library.entity;

import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 读者实体，对应数据库表 reader
 */
@TableName("reader")
public class Reader extends BaseEntity {

    private String readerNo;

    private String readerName;

    private String gender;

    private String phone;

    private String email;

    private Long userId;

    public String getReaderNo() {
        return readerNo;
    }

    public void setReaderNo(String readerNo) {
        this.readerNo = readerNo;
    }

    public String getReaderName() {
        return readerName;
    }

    public void setReaderName(String readerName) {
        this.readerName = readerName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
