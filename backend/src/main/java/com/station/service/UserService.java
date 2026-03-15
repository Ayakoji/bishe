package com.station.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.station.dto.ChangePasswordRequest;
import com.station.dto.LoginRequest;
import com.station.dto.LoginResponse;
import com.station.dto.UserProfileUpdateDTO;
import com.station.entity.User;
import com.station.mapper.UserMapper;
import com.station.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户服务
 */
@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 用户登录
     */
    public LoginResponse login(LoginRequest request) {
        // 查询用户
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername()));

        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 验证密码（兼容两种模式）
        boolean matches = false;
        String dbPassword = user.getPassword();

        // 尝试 BCrypt 验证
        try {
            matches = passwordEncoder.matches(request.getPassword(), dbPassword);
        } catch (Exception e) {
            // 如果不是 BCrypt 格式，尝试简单匹配（仅用于测试）
            if (dbPassword.equals(request.getPassword())) {
                matches = true;
            }
        }

        if (!matches) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new RuntimeException("用户已被禁用");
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
     * 根据 ID 获取用户
     */
    public User getById(Long id) {
        return userMapper.selectById(id);
    }

    /**
     * 更新用户资料
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean updateProfile(UserProfileUpdateDTO dto) {
        User user = userMapper.selectById(dto.getId());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setGender(dto.getGender());
        user.setBirthday(dto.getBirthday());
        user.setBio(dto.getBio());

        return userMapper.updateById(user) > 0;
    }

    /**
     * 修改密码
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean changePassword(ChangePasswordRequest request) {
        User user = userMapper.selectById(request.getUserId());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 验证旧密码
        boolean matches = false;
        try {
            matches = passwordEncoder.matches(request.getOldPassword(), user.getPassword());
        } catch (Exception e) {
            if (user.getPassword().equals(request.getOldPassword())) {
                matches = true;
            }
        }

        if (!matches) {
            throw new RuntimeException("原密码错误");
        }

        // 更新密码
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        return userMapper.updateById(user) > 0;
    }

    /**
     * 获取用户统计信息
     */
    public Map<String, Object> getUserStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();

        // 这里可以添加实际的统计逻辑
        // 暂时返回模拟数据
        stats.put("orderCount", 3);
        stats.put("passengerCount", 2);
        stats.put("totalSpent", 1486.00);

        return stats;
    }
}
