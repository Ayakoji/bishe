package com.station.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.station.common.Result;
import com.station.entity.Blacklist;
import com.station.service.BlacklistService;
import com.station.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 黑名单控制器
 */
@RestController
@RequestMapping("/admin/blacklist")
public class BlacklistController {

    @Autowired
    private BlacklistService blacklistService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 从请求头获取用户 ID
     */
    private Long getUserIdFromRequest(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);
            return jwtUtil.getUserId(token);
        }
        return null;
    }

    /**
     * 获取用户名
     */
    private String getUsernameFromRequest(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);
            return jwtUtil.getUsername(token);
        }
        return null;
    }

    /**
     * 分页查询黑名单列表
     */
    @GetMapping("/list")
    public Result<Page<Blacklist>> getBlacklistList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer status) {
        Page<Blacklist> page = blacklistService.getBlacklistList(pageNum, pageSize, username, status);
        return Result.success(page);
    }

    /**
     * 获取黑名单详情
     */
    @GetMapping("/{id}")
    public Result<Blacklist> getBlacklistDetail(@PathVariable Long id) {
        Blacklist blacklist = blacklistService.getBlacklistById(id);
        return Result.success(blacklist);
    }

    /**
     * 添加到黑名单（通过 username）
     */
    @PostMapping
    public Result<Boolean> addToBlacklist(@RequestBody Blacklist blacklist, HttpServletRequest request) {
        String operator = getUsernameFromRequest(request);

        // 必须传入 username
        if (blacklist.getUsername() == null || blacklist.getUsername().isEmpty()) {
            return Result.error("用户名不能为空");
        }

        boolean success = blacklistService.addToBlacklistByUsername(
            blacklist.getUsername(),
            blacklist.getReason(),
            operator,
            blacklist.getExpireTime()
        );
        return Result.success(success);
    }

    /**
     * 从黑名单移除
     */
    @PutMapping("/{id}/remove")
    public Result<Boolean> removeFromBlacklist(@PathVariable Long id, HttpServletRequest request) {
        String username = getUsernameFromRequest(request);
        boolean success = blacklistService.removeFromBlacklist(id, username);
        return Result.success(success);
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/batch")
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean success = blacklistService.deleteBatch(ids);
        return Result.success(success);
    }

    /**
     * 检查用户是否在黑名单中
     */
    @GetMapping("/check/{userId}")
    public Result<Map<String, Object>> checkUserInBlacklist(@PathVariable Long userId) {
        boolean inBlacklist = blacklistService.isInBlacklist(userId);
        Blacklist record = null;
        if (inBlacklist) {
            record = blacklistService.getBlacklistByUserId(userId);
        }
        return Result.success(Map.of(
                "inBlacklist", inBlacklist,
                "record", record
        ));
    }
}
