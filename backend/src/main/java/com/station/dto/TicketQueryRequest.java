package com.station.dto;

import lombok.Data;
import java.time.LocalDate;

/**
 * 余票查询请求 DTO
 */
@Data
public class TicketQueryRequest {

    /**
     * 出发站
     */
    private String fromStation;

    /**
     * 到达站
     */
    private String toStation;

    /**
     * 乘车日期
     */
    private LocalDate trainDate;
}
