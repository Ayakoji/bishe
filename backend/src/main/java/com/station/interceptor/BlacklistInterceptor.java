package com.station.interceptor;

import com.station.common.Result;
import com.station.service.BlacklistService;
import com.station.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;

/**
 * 黑名单拦截器
 * 在每次请求时检查用户是否在黑名单中
 */
@Component
public class BlacklistInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private BlacklistService blacklistService;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //  OPTIONS 请求直接放行（预检请求）
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 获取请求头中的 Authorization
        String authorization = request.getHeader("Authorization");

        // 如果没有 Token，直接放行（由 JWT 验证拦截器处理）
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return true;
        }

        String token = authorization.substring(7);

        // 验证 Token 是否有效
        if (!jwtUtil.validateToken(token)) {
            return true; // Token 无效，由 JWT 验证拦截器处理
        }

        // 从 Token 中获取用户 ID 和用户名
        Long userId = jwtUtil.getUserId(token);
        String username = jwtUtil.getUsername(token);

        // 检查用户是否在黑名单中
        boolean isInBlacklist = false;

        // 优先使用 userId 检查，如果 userId 为空则使用 username
        if (userId != null) {
            isInBlacklist = blacklistService.isInBlacklist(userId);
        } else if (username != null) {
            isInBlacklist = blacklistService.isInBlacklistByUsername(username);
        }

        // 如果在黑名单中，拒绝请求
        if (isInBlacklist) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");

            PrintWriter writer = response.getWriter();
            Result<?> result = Result.error("您已被列入黑名单，无法访问系统");
            writer.write(objectMapper.writeValueAsString(result));
            writer.flush();
            writer.close();

            return false;
        }

        return true;
    }
}
