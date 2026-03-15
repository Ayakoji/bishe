package com.station.dto;

import lombok.Data;

/**
 * 用户信息更新 DTO
 */
@Data
public class UserProfileUpdateDTO {

    /**
     * 用户 ID
     */
    private Long id;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 性别 0-未知 1-男 2-女
     */
    private Integer gender;

    /**
     * 出生日期
     */
    private String birthday;

    /**
     * 个人简介
     */
    private String bio;
}
