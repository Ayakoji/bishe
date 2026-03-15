package com.station.dto;

import lombok.Data;

/**
 * 用户登录响应 DTO
 */
@Data
public class LoginResponse {

    private Long userId;
    private String username;
    private String realName;
    private Integer role;
    private String token;
    private String avatar;
}
