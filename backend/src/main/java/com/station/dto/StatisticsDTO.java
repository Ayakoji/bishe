package com.station.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 运营统计 DTO
 */
@Data
public class StatisticsDTO {

    /**
     * 统计日期
     */
    private String statDate;

    /**
     * 车次数
     */
    private Integer trainCount;

    /**
     * 订单数
     */
    private Integer orderCount;

    /**
     * 旅客人数
     */
    private Integer passengerCount;

    /**
     * 售票数
     */
    private Integer ticketCount;

    /**
     * 退票数
     */
    private Integer refundCount;

    /**
     * 改签数
     */
    private Integer changeCount;

    /**
     * 总收入
     */
    private BigDecimal totalRevenue;

    /**
     * 今日数据：待支付订单数
     */
    private Integer pendingOrders;

    /**
     * 今日数据：已支付订单数
     */
    private Integer paidOrders;

    /**
     * 今日数据：已取消订单数
     */
    private Integer cancelledOrders;

    /**
     * 车次趋势（较上周百分比）
     */
    private Double trainTrend;

    /**
     * 订单趋势（较上周百分比）
     */
    private Double orderTrend;

    /**
     * 旅客趋势（较上周百分比）
     */
    private Double passengerTrend;

    /**
     * 收入趋势（较上周百分比）
     */
    private Double revenueTrend;
}
