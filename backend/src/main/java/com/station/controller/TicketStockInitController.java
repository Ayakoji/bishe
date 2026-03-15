package com.station.controller;

import com.station.common.Result;
import com.station.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * 余票库存初始化控制器（用于测试）
 */
@RestController
@RequestMapping("/ticket/stock")
public class TicketStockInitController {

    @Autowired
    private TicketService ticketService;

    /**
     * 初始化指定日期的余票库存
     * @param trainDate 日期 格式：yyyy-MM-dd
     */
    @PostMapping("/init")
    public Result<String> initStock(@RequestParam String trainDate) {
        try {
            LocalDate date = LocalDate.parse(trainDate);

            // 为所有车次初始化余票
            for (Long trainId = 1L; trainId <= 36L; trainId++) {
                ticketService.initStock(trainId, date);
            }

            return Result.success("余票库存初始化成功！日期：" + trainDate);
        } catch (Exception e) {
            return Result.error("初始化失败：" + e.getMessage());
        }
    }

    /**
     * 初始化今天和明天两天的余票库存
     */
    @PostMapping("/init-today")
    public Result<String> initTodayStock() {
        try {
            LocalDate today = LocalDate.now();
            LocalDate tomorrow = today.plusDays(1);

            for (Long trainId = 1L; trainId <= 36L; trainId++) {
                ticketService.initStock(trainId, today);
                ticketService.initStock(trainId, tomorrow);
            }

            return Result.success("今天和明天的余票库存初始化成功！");
        } catch (Exception e) {
            return Result.error("初始化失败：" + e.getMessage());
        }
    }
}
