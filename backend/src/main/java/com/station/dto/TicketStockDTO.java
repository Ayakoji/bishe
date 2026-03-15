package com.station.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 余票查询结果 DTO
 */
@Data
public class TicketStockDTO {

    private Long trainId;
    private String trainCode;
    private String fromStation;
    private String toStation;
    private String departureTime;
    private String arrivalTime;
    private Integer seatType;
    private String seatTypeName;
    private Integer availableStock;
    private BigDecimal price;
}
