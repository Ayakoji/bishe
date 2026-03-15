package com.station.controller;

import com.station.common.Result;
import com.station.dto.TicketQueryRequest;
import com.station.dto.TicketStockDTO;
import com.station.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 票务控制器
 */
@RestController
@RequestMapping("/ticket")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    /**
     * 余票查询
     */
    @GetMapping("/query")
    public Result<List<TicketStockDTO>> queryTickets(
            @RequestParam String fromStation,
            @RequestParam String toStation,
            @RequestParam String trainDate) {

        TicketQueryRequest request = new TicketQueryRequest();
        request.setFromStation(fromStation);
        request.setToStation(toStation);
        request.setTrainDate(java.time.LocalDate.parse(trainDate));

        List<TicketStockDTO> result = ticketService.queryTickets(request);
        return Result.success(result);
    }

    /**
     * 获取座位类型列表
     */
    @GetMapping("/seat-types")
    public Result<List<?>> getSeatTypes() {
        // 返回座位类型映射
        return Result.success(java.util.Arrays.asList(
                java.util.Map.of("value", 1, "label", "二等座"),
                java.util.Map.of("value", 2, "label", "一等座"),
                java.util.Map.of("value", 3, "label", "商务座"),
                java.util.Map.of("value", 4, "label", "硬座"),
                java.util.Map.of("value", 5, "label", "硬卧"),
                java.util.Map.of("value", 6, "label", "软卧")
        ));
    }
}
