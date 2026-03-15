package com.station.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.station.dto.LoginRequest;
import com.station.dto.LoginResponse;
import com.station.entity.Admin;
import com.station.entity.User;
import com.station.mapper.AdminMapper;
import com.station.mapper.UserMapper;
import com.station.service.BlacklistService;
import com.station.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 认证服务
 */
@Service
public class AuthService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private BlacklistService blacklistService;

    @Autowired
    private JwtUtil jwtUtil;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 用户登录（普通用户）
     */
    public LoginResponse login(LoginRequest request) {
        // 查询用户
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername()));

        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 验证密码（支持明文和 BCrypt）
        boolean matches = false;
        String dbPassword = user.getPassword();

        // 先检查是否是明文密码（快速路径）
        if (dbPassword.equals(request.getPassword())) {
            matches = true;
        } else {
            // 尝试 BCrypt 验证
            try {
                matches = passwordEncoder.matches(request.getPassword(), dbPassword);
            } catch (Exception e) {
                // BCrypt 验证失败
                matches = false;
            }
        }

        if (!matches) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new RuntimeException("用户已被禁用");
        }

        // 检查是否在黑名单中
        if (blacklistService.isInBlacklistByUsername(request.getUsername())) {
            throw new RuntimeException("该用户已在黑名单中，无法登录");
        }

        // 生成 Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        // 构建响应
        LoginResponse response = new LoginResponse();
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setRealName(user.getRealName());
        response.setRole(user.getRole());
        response.setToken(token);
        response.setAvatar(user.getAvatar());

        return response;
    }

    /**
     * 统一登录入口（自动判断账号类型）
     */
    public LoginResponse unifiedLogin(LoginRequest request) {
        // 先查询是否是管理员
        Admin admin = adminMapper.selectOne(new LambdaQueryWrapper<Admin>()
                .eq(Admin::getUsername, request.getUsername()));

        if (admin != null) {
            // 是管理员，使用管理员登录
            return adminLoginDirect(admin, request.getPassword());
        }

        // 不是管理员，尝试普通用户登录
        return login(request);
    }

    /**
     * 管理员直接登录（已知管理员存在）
     */
    private LoginResponse adminLoginDirect(Admin admin, String password) {
        // 验证密码（支持明文和 BCrypt）
        boolean matches = false;
        String dbPassword = admin.getPassword();

        // 先检查是否是明文密码（快速路径）
        if (dbPassword.equals(password)) {
            matches = true;
        } else {
            // 尝试 BCrypt 验证
            try {
                matches = passwordEncoder.matches(password, dbPassword);
            } catch (Exception e) {
                matches = false;
            }
        }

        if (!matches) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 检查状态
        if (admin.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }

        // 生成 Token
        String token = jwtUtil.generateToken(admin.getId(), admin.getUsername(), admin.getRole());

        // 构建响应
        LoginResponse response = new LoginResponse();
        response.setUserId(admin.getId());
        response.setUsername(admin.getUsername());
        response.setRealName(admin.getRealName());
        response.setRole(admin.getRole());
        response.setToken(token);

        return response;
    }

    /**
     * 用户注册
     */
    @Transactional(rollbackFor = Exception.class)
    public User register(String username, String password, String phone, String email, String realName) {
        // 检查用户名是否存在（用户表）
        User existUser = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));

        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        // 检查管理员表
        Admin existAdmin = adminMapper.selectOne(new LambdaQueryWrapper<Admin>()
                .eq(Admin::getUsername, username));

        if (existAdmin != null) {
            throw new RuntimeException("用户名已存在");
        }

        // 创建用户
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setPhone(phone);
        user.setEmail(email);
        user.setRealName(realName);
        user.setRole(1);
        user.setStatus(1);

        userMapper.insert(user);
        return user;
    }
}
