package com.station.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 订单实体
 */
@Data
@TableName("t_order")
public class Order {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;

    private Long userId;

    private Long trainId;

    private String trainCode;

    private LocalDate trainDate;

    private String fromStation;

    private String toStation;

    private LocalDateTime departureTime;

    private LocalDateTime arrivalTime;

    private BigDecimal totalAmount;

    private Integer ticketCount;

    private Integer seatType;

    private Integer orderStatus;

    private Integer paymentMethod;

    private LocalDateTime paymentTime;

    private LocalDateTime ticketTime;

    private LocalDateTime cancelTime;

    private String cancelReason;

    private BigDecimal refundAmount;

    private LocalDateTime refundTime;

    private Integer refundStatus; // 0-未退票，1-已退票，2-已改签

    private Integer refundType; // 退票类型：1-开车前 8 天以上，2-开车前 48 小时以上，3-开车前 24 小时以上，4-开车前不足 24 小时

    private String refundReason; // 退票原因

    private BigDecimal priceDifference; // 改签差价（正数补钱，负数退钱）

    private LocalDateTime changeTime; // 改签时间

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
