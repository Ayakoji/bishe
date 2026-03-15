package com.station.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.station.entity.OperationLog;
import com.station.mapper.OperationLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 操作日志服务
 */
@Service
public class OperationLogService {

    @Autowired
    private OperationLogMapper operationLogMapper;

    /**
     * 分页查询操作日志
     */
    public Page<OperationLog> getOperationLogList(Integer pageNum, Integer pageSize, String operator,
                                                   String module, String operation, LocalDateTime startTime,
                                                   LocalDateTime endTime) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (operator != null && !operator.isEmpty()) {
            wrapper.like(OperationLog::getOperator, operator);
        }
        if (module != null && !module.isEmpty()) {
            wrapper.eq(OperationLog::getModule, module);
        }
        if (operation != null && !operation.isEmpty()) {
            wrapper.like(OperationLog::getOperation, operation);
        }
        if (startTime != null) {
            wrapper.ge(OperationLog::getCreateTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(OperationLog::getCreateTime, endTime);
        }
        wrapper.orderByDesc(OperationLog::getCreateTime);
        return operationLogMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    /**
     * 根据 ID 获取日志
     */
    public OperationLog getLogById(Long id) {
        return operationLogMapper.selectById(id);
    }

    /**
     * 添加操作日志
     */
    public boolean addLog(OperationLog log) {
        log.setCreateTime(LocalDateTime.now());
        return operationLogMapper.insert(log) > 0;
    }

    /**
     * 批量删除
     */
    public boolean deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        return operationLogMapper.deleteBatchIds(ids) > 0;
    }

    /**
     * 清理指定天数前的日志
     */
    public boolean cleanOldLogs(Integer days) {
        if (days == null || days <= 0) {
            return false;
        }
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(days);
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.lt(OperationLog::getCreateTime, cutoffDate);
        return operationLogMapper.delete(wrapper) > 0;
    }
}
