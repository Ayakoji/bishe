package com.station.controller;

import com.station.common.Result;
import com.station.dto.StatisticsDTO;
import com.station.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * 统计控制器
 */
@RestController
@RequestMapping("/admin/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    /**
     * 获取运营统计数据
     */
    @GetMapping
    public Result<StatisticsDTO> getStatistics(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {

        if (date == null) {
            date = LocalDate.now();
        }

        StatisticsDTO stats = statisticsService.getStatistics(date);
        return Result.success(stats);
    }

    /**
     * 获取今日统计（简易版）
     */
    @GetMapping("/today")
    public Result<StatisticsDTO> getTodayStatistics() {
        StatisticsDTO stats = statisticsService.getSimpleStatistics();
        return Result.success(stats);
    }
}
