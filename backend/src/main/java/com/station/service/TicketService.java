package com.station.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.station.dto.TicketQueryRequest;
import com.station.dto.TicketStockDTO;
import com.station.entity.TicketPrice;
import com.station.entity.TicketStock;
import com.station.entity.Train;
import com.station.mapper.TicketPriceMapper;
import com.station.mapper.TicketStockMapper;
import com.station.mapper.TrainMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 票务服务
 */
@Service
public class TicketService {

    @Autowired
    private TicketStockMapper ticketStockMapper;

    @Autowired
    private TicketPriceMapper ticketPriceMapper;

    @Autowired
    private TrainMapper trainMapper;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * 查询余票
     */
    public List<TicketStockDTO> queryTickets(TicketQueryRequest request) {
        List<TicketStockDTO> result = new ArrayList<>();

        // 1. 查询符合条件的余票记录（移除 availableStock > 0 限制，显示所有车次）
        LambdaQueryWrapper<TicketStock> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TicketStock::getFromStation, request.getFromStation())
                .eq(TicketStock::getToStation, request.getToStation())
                .eq(TicketStock::getTrainDate, request.getTrainDate());

        List<TicketStock> stocks = ticketStockMapper.selectList(wrapper);

        // 2. 组装返回数据
        for (TicketStock stock : stocks) {
            TicketStockDTO dto = new TicketStockDTO();

            // 车次信息
            Train train = trainMapper.selectById(stock.getTrainId());
            if (train != null) {
                dto.setTrainId(train.getId());
                dto.setTrainCode(train.getTrainCode());
                dto.setFromStation(stock.getFromStation());
                dto.setToStation(stock.getToStation());

                // 格式化时间
                if (train.getStartTime() != null) {
                    dto.setDepartureTime(train.getStartTime().format(TIME_FORMATTER));
                }
                if (train.getEndTime() != null) {
                    dto.setArrivalTime(train.getEndTime().format(TIME_FORMATTER));
                }
            }

            // 余票信息
            dto.setSeatType(stock.getSeatType());
            dto.setSeatTypeName(getSeatTypeName(stock.getSeatType()));
            dto.setAvailableStock(stock.getAvailableStock());

            // 查询票价
            TicketPrice price = ticketPriceMapper.selectOne(new LambdaQueryWrapper<TicketPrice>()
                    .eq(TicketPrice::getTrainId, stock.getTrainId())
                    .eq(TicketPrice::getFromStation, stock.getFromStation())
                    .eq(TicketPrice::getToStation, stock.getToStation())
                    .eq(TicketPrice::getSeatType, stock.getSeatType()));

            if (price != null) {
                dto.setPrice(price.getPrice());
            }

            result.add(dto);
        }

        return result;
    }

    /**
     * 获取座位类型名称
     */
    public String getSeatTypeName(Integer seatType) {
        switch (seatType) {
            case 1: return "二等座";
            case 2: return "一等座";
            case 3: return "商务座";
            case 4: return "硬座";
            case 5: return "硬卧";
            case 6: return "软卧";
            default: return "未知";
        }
    }

    /**
     * 获取座位类型名称（用于前端显示）
     */
    public static String getSeatTypeNameStatic(Integer seatType) {
        switch (seatType) {
            case 1: return "二等座";
            case 2: return "一等座";
            case 3: return "商务座";
            case 4: return "硬座";
            case 5: return "硬卧";
            case 6: return "软卧";
            default: return "未知";
        }
    }

    /**
     * 锁定库存（下单时调用）
     */
    public boolean lockStock(Long stockId, int count) {
        TicketStock stock = ticketStockMapper.selectById(stockId);
        if (stock == null || stock.getAvailableStock() < count) {
            return false;
        }

        stock.setAvailableStock(stock.getAvailableStock() - count);
        stock.setLockedStock(stock.getLockedStock() + count);

        return ticketStockMapper.updateById(stock) > 0;
    }

    /**
     * 扣减库存（支付成功后调用）
     */
    public boolean decreaseStock(Long stockId, int count) {
        TicketStock stock = ticketStockMapper.selectById(stockId);
        if (stock == null || stock.getLockedStock() < count) {
            return false;
        }

        stock.setLockedStock(stock.getLockedStock() - count);
        stock.setSoldStock(stock.getSoldStock() + count);

        return ticketStockMapper.updateById(stock) > 0;
    }

    /**
     * 释放库存（取消订单时调用）
     */
    public boolean releaseStock(Long stockId, int count) {
        TicketStock stock = ticketStockMapper.selectById(stockId);
        if (stock == null || stock.getLockedStock() < count) {
            return false;
        }

        stock.setAvailableStock(stock.getAvailableStock() + count);
        stock.setLockedStock(stock.getLockedStock() - count);

        return ticketStockMapper.updateById(stock) > 0;
    }

    /**
     * 初始化余票库存（每天为车次生成余票）
     */
    public void initStock(Long trainId, LocalDate date) {
        // 获取车次信息
        Train train = trainMapper.selectById(trainId);
        if (train == null) {
            return;
        }

        // 为始发站到终点站初始化余票
        initStockForRoute(trainId, date, train.getStartStation(), train.getEndStation());
    }

    /**
     * 初始化指定区间的余票
     */
    public void initStockForRoute(Long trainId, LocalDate date, String fromStation, String toStation) {
        // 检查是否已存在
        TicketStock existStock = ticketStockMapper.selectOne(new LambdaQueryWrapper<TicketStock>()
                .eq(TicketStock::getTrainId, trainId)
                .eq(TicketStock::getTrainDate, date)
                .eq(TicketStock::getFromStation, fromStation)
                .eq(TicketStock::getToStation, toStation));

        if (existStock != null) {
            return;  // 已存在，无需初始化
        }

        // 为每种座位类型生成库存
        for (int seatType = 1; seatType <= 6; seatType++) {
            TicketStock stock = new TicketStock();
            stock.setTrainId(trainId);
            stock.setTrainDate(date);
            stock.setFromStation(fromStation);
            stock.setToStation(toStation);
            stock.setSeatType(seatType);
            stock.setTotalStock(100);  // 默认 100 张票
            stock.setAvailableStock(100);
            stock.setLockedStock(0);
            stock.setSoldStock(0);

            ticketStockMapper.insert(stock);
        }
    }
}
