package com.station.controller;

import com.station.common.Result;
import com.station.dto.ChangePasswordRequest;
import com.station.dto.LoginRequest;
import com.station.dto.LoginResponse;
import com.station.dto.UserProfileUpdateDTO;
import com.station.entity.User;
import com.station.service.UserService;
import com.station.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 从请求头获取用户 ID
     */
    private Long getUserIdFromRequest(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);
            try {
                return jwtUtil.getUserId(token);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }
        return null;
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = userService.login(request);
        return Result.success(response);
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/info/me")
    public Result<User> getUserInfo(HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        if (userId == null) {
            return Result.error("用户未登录");
        }
        User user = userService.getById(userId);
        return Result.success(user);
    }

    /**
     * 更新用户资料
     */
    @PutMapping("/profile")
    public Result<Boolean> updateProfile(@RequestBody UserProfileUpdateDTO dto, HttpServletRequest request) {
        // 从 token 中获取用户 ID，确保安全
        Long userId = getUserIdFromRequest(request);
        if (userId == null) {
            return Result.error("用户未登录");
        }
        dto.setId(userId);
        boolean success = userService.updateProfile(dto);
        return Result.success(success);
    }

    /**
     * 修改密码
     */
    @PostMapping("/change-password")
    public Result<Boolean> changePassword(@RequestBody ChangePasswordRequest request) {
        boolean success = userService.changePassword(request);
        return Result.success(success);
    }

    /**
     * 刷新 Token
     */
    @PostMapping("/refresh-token")
    public Result<Map<String, String>> refreshToken(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);
            try {
                // 验证 token 是否有效（未过期）
                if (jwtUtil.validateToken(token)) {
                    String newToken = jwtUtil.refreshToken(token);
                    if (newToken != null) {
                        Map<String, String> result = new HashMap<>();
                        result.put("token", newToken);
                        return Result.success(result);
                    }
                }
            } catch (Exception e) {
                // token 无效或已过期
            }
        }
        return Result.error("Token 已过期，请重新登录");
    }

    /**
     * 获取用户统计信息
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getUserStats(HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        if (userId == null) {
            return Result.error("用户未登录");
        }
        Map<String, Object> stats = userService.getUserStats(userId);
        return Result.success(stats);
    }
}
