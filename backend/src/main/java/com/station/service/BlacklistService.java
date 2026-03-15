package com.station.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.station.entity.Blacklist;
import com.station.entity.User;
import com.station.mapper.BlacklistMapper;
import com.station.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 黑名单服务
 */
@Service
public class BlacklistService {

    @Autowired
    private BlacklistMapper blacklistMapper;

    @Autowired
    private UserMapper userMapper;

    /**
     * 分页查询黑名单列表
     */
    public Page<Blacklist> getBlacklistList(Integer pageNum, Integer pageSize, String username, Integer status) {
        LambdaQueryWrapper<Blacklist> wrapper = new LambdaQueryWrapper<>();
        if (username != null && !username.isEmpty()) {
            wrapper.like(Blacklist::getUsername, username);
        }
        if (status != null) {
            wrapper.eq(Blacklist::getStatus, status);
        }
        wrapper.orderByDesc(Blacklist::getCreateTime);
        return blacklistMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    /**
     * 获取黑名单详情
     */
    public Blacklist getBlacklistById(Long id) {
        return blacklistMapper.selectById(id);
    }

    /**
     * 根据用户 ID 获取黑名单记录
     */
    public Blacklist getBlacklistByUserId(Long userId) {
        LambdaQueryWrapper<Blacklist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Blacklist::getUserId, userId)
               .eq(Blacklist::getStatus, 1);
        // 检查是否过期
        wrapper.and(w -> w
            .isNull(Blacklist::getExpireTime)
            .or().gt(Blacklist::getExpireTime, LocalDateTime.now())
        );
        return blacklistMapper.selectOne(wrapper);
    }

    /**
     * 根据用户名获取黑名单记录
     */
    public Blacklist getBlacklistByUsername(String username) {
        LambdaQueryWrapper<Blacklist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Blacklist::getUsername, username)
               .eq(Blacklist::getStatus, 1);
        // 检查是否过期
        wrapper.and(w -> w
            .isNull(Blacklist::getExpireTime)
            .or().gt(Blacklist::getExpireTime, LocalDateTime.now())
        );
        return blacklistMapper.selectOne(wrapper);
    }

    /**
     * 检查用户是否在黑名单中（通过 userId）
     */
    public boolean isInBlacklist(Long userId) {
        Blacklist blacklist = getBlacklistByUserId(userId);
        return blacklist != null;
    }

    /**
     * 检查用户是否在黑名单中（通过 username）
     */
    public boolean isInBlacklistByUsername(String username) {
        Blacklist blacklist = getBlacklistByUsername(username);
        return blacklist != null;
    }

    /**
     * 添加到黑名单（通过 username）
     */
    public boolean addToBlacklistByUsername(String username, String reason, String operator, LocalDateTime expireTime) {
        // 先根据用户名查询用户
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));

        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 检查是否已存在（查询所有记录，不管 status 是什么）
        Blacklist existing = blacklistMapper.selectOne(new LambdaQueryWrapper<Blacklist>()
                .eq(Blacklist::getUserId, user.getId()));

        if (existing != null) {
            // 如果已存在，更新状态
            existing.setStatus(1);
            existing.setReason(reason);
            existing.setExpireTime(expireTime);
            existing.setOperator(operator);
            return blacklistMapper.updateById(existing) > 0;
        }

        Blacklist blacklist = new Blacklist();
        blacklist.setUserId(user.getId());
        blacklist.setUsername(username);
        blacklist.setReason(reason);
        blacklist.setOperator(operator);
        blacklist.setExpireTime(expireTime);
        blacklist.setStatus(1);
        blacklist.setCreateTime(LocalDateTime.now());
        return blacklistMapper.insert(blacklist) > 0;
    }

    /**
     * 添加到黑名单（通过 userId，兼容旧版本）
     */
    public boolean addToBlacklist(Blacklist blacklist) {
        if (blacklist.getUserId() == null) {
            throw new RuntimeException("用户 ID 不能为空");
        }

        // 检查是否已存在
        Blacklist existing = getBlacklistByUserId(blacklist.getUserId());
        if (existing != null) {
            // 如果已存在，更新状态
            existing.setStatus(1);
            existing.setReason(blacklist.getReason());
            existing.setExpireTime(blacklist.getExpireTime());
            existing.setOperator(blacklist.getOperator());
            return blacklistMapper.updateById(existing) > 0;
        }

        blacklist.setStatus(1);
        blacklist.setCreateTime(LocalDateTime.now());
        return blacklistMapper.insert(blacklist) > 0;
    }

    /**
     * 从黑名单移除
     */
    public boolean removeFromBlacklist(Long id, String operator) {
        Blacklist blacklist = blacklistMapper.selectById(id);
        if (blacklist != null) {
            blacklist.setStatus(0);
            blacklist.setOperator(operator);
            return blacklistMapper.updateById(blacklist) > 0;
        }
        return false;
    }

    /**
     * 批量删除
     */
    public boolean deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        return blacklistMapper.deleteBatchIds(ids) > 0;
    }
}
