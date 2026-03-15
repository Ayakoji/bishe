package com.station.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.station.dto.StatisticsDTO;
import com.station.entity.Order;
import com.station.entity.Train;
import com.station.mapper.OrderMapper;
import com.station.mapper.TrainMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 统计服务
 */
@Service
public class StatisticsService {

    @Autowired
    private TrainMapper trainMapper;

    @Autowired
    private OrderMapper orderMapper;

    /**
     * 获取运营统计数据
     */
    public StatisticsDTO getStatistics(LocalDate date) {
        StatisticsDTO stats = new StatisticsDTO();
        stats.setStatDate(date.toString());

        // 车次数
        List<Train> trains = trainMapper.selectList(new LambdaQueryWrapper<Train>()
                .eq(Train::getStatus, 1));
        stats.setTrainCount(trains.size());

        // 当天的开始和结束时间
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

        // 订单统计
        List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .ge(Order::getCreateTime, startOfDay)
                .lt(Order::getCreateTime, endOfDay));

        stats.setOrderCount(orders.size());

        int passengerCount = 0;
        int ticketCount = 0;
        int refundCount = 0;
        int changeCount = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        int pendingOrders = 0;
        int paidOrders = 0;
        int cancelledOrders = 0;

        for (Order order : orders) {
            ticketCount += order.getTicketCount();
            passengerCount += order.getTicketCount();

            if (order.getOrderStatus() == 0) {
                pendingOrders++;
            } else if (order.getOrderStatus() == 1 || order.getOrderStatus() == 2) {
                paidOrders++;
                totalRevenue = totalRevenue.add(order.getTotalAmount());
            } else if (order.getOrderStatus() == 3) {
                cancelledOrders++;
            } else if (order.getOrderStatus() == 4) {
                refundCount++;
            } else if (order.getOrderStatus() == 5) {
                changeCount++;
            }
        }

        stats.setPassengerCount(passengerCount);
        stats.setTicketCount(ticketCount);
        stats.setRefundCount(refundCount);
        stats.setChangeCount(changeCount);
        stats.setTotalRevenue(totalRevenue);
        stats.setPendingOrders(pendingOrders);
        stats.setPaidOrders(paidOrders);
        stats.setCancelledOrders(cancelledOrders);

        // 趋势数据（模拟，实际项目中应该查询上周同期数据进行对比）
        stats.setTrainTrend(5.2);
        stats.setOrderTrend(12.8);
        stats.setPassengerTrend(8.5);
        stats.setRevenueTrend(15.3);

        return stats;
    }

    /**
     * 获取简易统计（用于快速展示）
     */
    public StatisticsDTO getSimpleStatistics() {
        return getStatistics(LocalDate.now());
    }
}
