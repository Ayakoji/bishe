package com.station.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.station.common.Result;
import com.station.entity.OperationLog;
import com.station.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 操作日志控制器
 */
@RestController
@RequestMapping("/admin/operation-log")
public class OperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    /**
     * 分页查询操作日志
     */
    @GetMapping("/list")
    public Result<Page<OperationLog>> getOperationLogList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String operator,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String operation,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        Page<OperationLog> page = operationLogService.getOperationLogList(
                pageNum, pageSize, operator, module, operation, startTime, endTime);
        return Result.success(page);
    }

    /**
     * 获取日志详情
     */
    @GetMapping("/{id}")
    public Result<OperationLog> getLogDetail(@PathVariable Long id) {
        OperationLog log = operationLogService.getLogById(id);
        return Result.success(log);
    }

    /**
     * 手动添加操作日志（供内部调用也可用）
     */
    @PostMapping
    public Result<Boolean> addLog(@RequestBody OperationLog log) {
        boolean success = operationLogService.addLog(log);
        return Result.success(success);
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/batch")
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean success = operationLogService.deleteBatch(ids);
        return Result.success(success);
    }

    /**
     * 清理旧日志
     */
    @PostMapping("/clean")
    public Result<Boolean> cleanOldLogs(@RequestBody Map<String, Integer> params) {
        Integer days = params.get("days");
        boolean success = operationLogService.cleanOldLogs(days);
        return Result.success(success);
    }

    /**
     * 获取模块统计
     */
    @GetMapping("/modules")
    public Result<List<String>> getModules() {
        // 返回固定的模块列表
        return Result.success(List.of(
                "用户管理", "车次管理", "站点管理", "订单管理",
                "乘客管理", "公告管理", "黑名单管理", "日志管理"
        ));
    }
}
