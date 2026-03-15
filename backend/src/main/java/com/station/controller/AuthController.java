package com.station.controller;

import com.station.common.Result;
import com.station.dto.LoginRequest;
import com.station.dto.RegisterRequest;
import com.station.dto.LoginResponse;
import com.station.entity.User;
import com.station.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * 统一登录入口（支持管理员和普通用户）
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.unifiedLogin(request);
        return Result.success(response);
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<User> register(@Valid @RequestBody RegisterRequest request) {
        User user = authService.register(request.getUsername(), request.getPassword(), request.getPhone(), request.getEmail(), request.getRealName());
        return Result.success(user);
    }
}
