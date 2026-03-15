package com.station.service;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.station.dto.CreateOrderRequest;
import com.station.dto.PassengerDTO;
import com.station.entity.*;
import com.station.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 订单服务
 */
@Service
public class OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private TicketStockMapper ticketStockMapper;

    @Autowired
    private TrainMapper trainMapper;

    @Autowired
    private TicketPriceMapper ticketPriceMapper;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    /**
     * 创建订单
     */
    @Transactional(rollbackFor = Exception.class)
    public Order createOrder(CreateOrderRequest request, Long userId) {
        // 1. 验证车次
        Train train = trainMapper.selectById(request.getTrainId());
        if (train == null) {
            throw new RuntimeException("车次不存在");
        }

        // 2. 查询余票
        LocalDate trainDate = LocalDate.parse(request.getTrainDate());
        TicketStock stock = ticketStockMapper.selectOne(new LambdaQueryWrapper<TicketStock>()
                .eq(TicketStock::getTrainId, request.getTrainId())
                .eq(TicketStock::getTrainDate, trainDate)
                .eq(TicketStock::getFromStation, request.getFromStation())
                .eq(TicketStock::getToStation, request.getToStation())
                .eq(TicketStock::getSeatType, request.getSeatType()));

        if (stock == null) {
            throw new RuntimeException("该车次暂无余票");
        }

        int ticketCount = request.getPassengers().size();
        if (stock.getAvailableStock() < ticketCount) {
            throw new RuntimeException("余票不足");
        }

        // 3. 计算总价
        BigDecimal totalPrice = request.getPrice().multiply(new BigDecimal(ticketCount));

        // 4. 生成订单号
        String orderNo = generateOrderNo();

        // 5. 创建订单
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setTrainId(request.getTrainId());
        order.setTrainCode(request.getTrainCode());
        order.setTrainDate(trainDate);
        order.setFromStation(request.getFromStation());
        order.setToStation(request.getToStation());

        // 设置发车时间
        if (train.getStartTime() != null) {
            order.setDepartureTime(LocalDateTime.of(trainDate, train.getStartTime()));
        }
        if (train.getEndTime() != null) {
            order.setArrivalTime(LocalDateTime.of(trainDate, train.getEndTime()));
        }

        order.setTotalAmount(totalPrice);
        order.setTicketCount(ticketCount);
        order.setSeatType(request.getSeatType());
        order.setOrderStatus(0); // 待支付
        order.setRefundStatus(0);

        orderMapper.insert(order);

        // 6. 锁定库存
        stock.setAvailableStock(stock.getAvailableStock() - ticketCount);
        stock.setLockedStock(stock.getLockedStock() + ticketCount);
        ticketStockMapper.updateById(stock);

        // 7. 创建订单详情（简化版，暂不分配座位）
        for (PassengerDTO passenger : request.getPassengers()) {
            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setPassengerName(passenger.getName());
            item.setPassengerIdCard(passenger.getIdCard());
            item.setPassengerType(passenger.getPassengerType());
            item.setTicketPrice(request.getPrice());
            // 座位信息暂空，实际应该分配座位
            orderItemMapper.insert(item);
        }

        return order;
    }

    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        String date = LocalDate.now().format(DATE_FORMATTER);
        String uuid = IdUtil.fastSimpleUUID().substring(0, 8).toUpperCase();
        return "ORD" + date + uuid;
    }

    /**
     * 支付订单
     */
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(String orderNo, Integer paymentMethod) {
        Order order = orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderNo, orderNo));

        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getOrderStatus() != 0) {
            throw new RuntimeException("订单状态异常");
        }

        // 更新订单状态
        order.setOrderStatus(1); // 已支付
        order.setPaymentMethod(paymentMethod);
        order.setPaymentTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    /**
     * 取消订单
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(String orderNo, String reason) {
        Order order = orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderNo, orderNo));

        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getOrderStatus() != 0 && order.getOrderStatus() != 1) {
            throw new RuntimeException("订单状态异常，无法取消");
        }

        // 恢复库存
        TicketStock stock = ticketStockMapper.selectOne(new LambdaQueryWrapper<TicketStock>()
                .eq(TicketStock::getTrainId, order.getTrainId())
                .eq(TicketStock::getTrainDate, order.getTrainDate())
                .eq(TicketStock::getFromStation, order.getFromStation())
                .eq(TicketStock::getToStation, order.getToStation())
                .eq(TicketStock::getSeatType, order.getSeatType()));

        if (stock != null) {
            int lockedCount = order.getOrderStatus() == 1 ? order.getTicketCount() : 0;
            int availableCount = order.getOrderStatus() == 0 ? order.getTicketCount() : 0;

            if (lockedCount > 0) {
                stock.setLockedStock(stock.getLockedStock() - lockedCount);
                stock.setAvailableStock(stock.getAvailableStock() + lockedCount);
            }
            if (availableCount > 0) {
                stock.setAvailableStock(stock.getAvailableStock() + availableCount);
            }
            ticketStockMapper.updateById(stock);
        }

        // 更新订单状态
        order.setOrderStatus(3); // 已取消
        order.setCancelReason(reason);
        order.setCancelTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    /**
     * 获取订单详情
     */
    public Order getOrderDetail(String orderNo) {
        return orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderNo, orderNo));
    }

    /**
     * 获取用户订单列表
     */
    public List<Order> getUserOrders(Long userId, Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        if (status != null) {
            wrapper.eq(Order::getOrderStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        return orderMapper.selectList(wrapper);
    }

    /**
     * 后台管理 - 获取所有订单（不分页，简化版）
     */
    public List<Order> getAllOrders(Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Order::getOrderStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        return orderMapper.selectList(wrapper);
    }

    /**
     * 退票处理
     */
    @Transactional(rollbackFor = Exception.class)
    public void refundOrder(String orderNo, Integer refundType, String reason) {
        Order order = orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderNo, orderNo));

        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getOrderStatus() != 1 && order.getOrderStatus() != 2) {
            throw new RuntimeException("订单状态异常，无法退票");
        }

        // 检查是否已退票
        if (order.getRefundStatus() == 1) {
            throw new RuntimeException("该订单已退票");
        }

        // 计算退票手续费
        BigDecimal refundAmount = calculateRefundAmount(order, refundType);

        // 恢复库存
        TicketStock stock = ticketStockMapper.selectOne(new LambdaQueryWrapper<TicketStock>()
                .eq(TicketStock::getTrainId, order.getTrainId())
                .eq(TicketStock::getTrainDate, order.getTrainDate())
                .eq(TicketStock::getFromStation, order.getFromStation())
                .eq(TicketStock::getToStation, order.getToStation())
                .eq(TicketStock::getSeatType, order.getSeatType()));

        if (stock != null) {
            stock.setAvailableStock(stock.getAvailableStock() + order.getTicketCount());
            stock.setSoldStock(stock.getSoldStock() - order.getTicketCount());
            ticketStockMapper.updateById(stock);
        }

        // 更新订单状态
        order.setOrderStatus(4); // 已退票
        order.setRefundStatus(1); // 已退票
        order.setRefundType(refundType);
        order.setRefundReason(reason);
        order.setRefundAmount(refundAmount);
        order.setRefundTime(LocalDateTime.now());
        orderMapper.updateById(order);

        // 创建电子票记录（状态为已退票）
        // TODO: 实际业务中应该更新电子票状态
    }

    /**
     * 计算退票金额
     * @param order 订单
     * @param refundType 退票类型：1-开车前 8 天以上，2-开车前 48 小时以上，3-开车前 24 小时以上，4-开车前不足 24 小时
     * @return 应退金额
     */
    private BigDecimal calculateRefundAmount(Order order, Integer refundType) {
        BigDecimal totalAmount = order.getTotalAmount();

        // 退票手续费比例
        BigDecimal feeRate;
        switch (refundType != null ? refundType : 4) {
            case 1: // 开车前 8 天以上，免手续费
                feeRate = new BigDecimal("0");
                break;
            case 2: // 开车前 48 小时以上，5% 手续费
                feeRate = new BigDecimal("0.05");
                break;
            case 3: // 开车前 24 小时以上，10% 手续费
                feeRate = new BigDecimal("0.10");
                break;
            case 4: // 开车前不足 24 小时，20% 手续费
            default:
                feeRate = new BigDecimal("0.20");
                break;
        }

        BigDecimal fee = totalAmount.multiply(feeRate).setScale(2, BigDecimal.ROUND_HALF_UP);
        return totalAmount.subtract(fee);
    }

    /**
     * 改签处理
     */
    @Transactional(rollbackFor = Exception.class)
    public void changeOrder(String orderNo, Long newTrainId, String newTrainDate,
                            String newFromStation, String newToStation, Integer newSeatType) {
        Order order = orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderNo, orderNo));

        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getOrderStatus() != 1 && order.getOrderStatus() != 2) {
            throw new RuntimeException("订单状态异常，无法改签");
        }

        // 检查是否已改签
        if (order.getRefundStatus() == 2) {
            throw new RuntimeException("该订单已改签");
        }

        // 验证新车次
        Train newTrain = trainMapper.selectById(newTrainId);
        if (newTrain == null) {
            throw new RuntimeException("新车次不存在");
        }

        // 查询新车次余票
        LocalDate trainDate = LocalDate.parse(newTrainDate);
        TicketStock newStock = ticketStockMapper.selectOne(new LambdaQueryWrapper<TicketStock>()
                .eq(TicketStock::getTrainId, newTrainId)
                .eq(TicketStock::getTrainDate, trainDate)
                .eq(TicketStock::getFromStation, newFromStation)
                .eq(TicketStock::getToStation, newToStation)
                .eq(TicketStock::getSeatType, newSeatType));

        if (newStock == null) {
            throw new RuntimeException("新车次暂无余票");
        }

        if (newStock.getAvailableStock() < order.getTicketCount()) {
            throw new RuntimeException("新车次余票不足");
        }

        // 查询新车次票价
        TicketPrice newPrice = ticketPriceMapper.selectOne(new LambdaQueryWrapper<TicketPrice>()
                .eq(TicketPrice::getTrainId, newTrainId)
                .eq(TicketPrice::getFromStation, newFromStation)
                .eq(TicketPrice::getToStation, newToStation)
                .eq(TicketPrice::getSeatType, newSeatType));

        if (newPrice == null) {
            throw new RuntimeException("新车次票价信息不存在");
        }

        // 计算差价
        BigDecimal newTotalPrice = newPrice.getPrice().multiply(new BigDecimal(order.getTicketCount()));
        BigDecimal priceDifference = newTotalPrice.subtract(order.getTotalAmount());

        // 恢复原订单库存
        TicketStock oldStock = ticketStockMapper.selectOne(new LambdaQueryWrapper<TicketStock>()
                .eq(TicketStock::getTrainId, order.getTrainId())
                .eq(TicketStock::getTrainDate, order.getTrainDate())
                .eq(TicketStock::getFromStation, order.getFromStation())
                .eq(TicketStock::getToStation, order.getToStation())
                .eq(TicketStock::getSeatType, order.getSeatType()));

        if (oldStock != null) {
            oldStock.setAvailableStock(oldStock.getAvailableStock() + order.getTicketCount());
            oldStock.setSoldStock(oldStock.getSoldStock() - order.getTicketCount());
            ticketStockMapper.updateById(oldStock);
        }

        // 锁定新车次库存
        newStock.setAvailableStock(newStock.getAvailableStock() - order.getTicketCount());
        newStock.setLockedStock(newStock.getLockedStock() + order.getTicketCount());
        ticketStockMapper.updateById(newStock);

        // 更新订单信息
        order.setTrainId(newTrainId);
        order.setTrainCode(newTrain.getTrainCode());
        order.setTrainDate(trainDate);
        order.setFromStation(newFromStation);
        order.setToStation(newToStation);
        order.setSeatType(newSeatType);
        order.setTotalAmount(newTotalPrice);
        order.setPriceDifference(priceDifference);
        order.setRefundStatus(2); // 已改签
        order.setChangeTime(LocalDateTime.now());

        if (newTrain.getStartTime() != null) {
            order.setDepartureTime(LocalDateTime.of(trainDate, newTrain.getStartTime()));
        }
        if (newTrain.getEndTime() != null) {
            order.setArrivalTime(LocalDateTime.of(trainDate, newTrain.getEndTime()));
        }

        orderMapper.updateById(order);
    }

    /**
     * 导出订单数据为 Excel (CSV 格式)
     */
    public void exportOrders(javax.servlet.http.HttpServletResponse response, Integer status) {
        try {
            // 查询订单数据
            LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
            if (status != null) {
                wrapper.eq(Order::getOrderStatus, status);
            }
            wrapper.orderByDesc(Order::getCreateTime);

            List<Order> orders = orderMapper.selectList(wrapper);

            // 设置响应
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");

            // 简化版：输出 CSV 格式
            java.io.OutputStream os = response.getOutputStream();
            java.io.BufferedOutputStream bos = new java.io.BufferedOutputStream(os);

            // 写入 BOM 头（Excel 识别 UTF-8）
            bos.write(new byte[]{(byte)0xEF, (byte)0xBB, (byte)0xBF});

            // 写入表头
            String header = "订单号\t用户名\t车次\t出发站\t到达站\t发车时间\t票数\t金额\t状态\t创建时间\r\n";
            bos.write(header.getBytes("UTF-8"));

            // 状态映射
            String[] statusNames = {"待支付", "已支付", "已出票", "已取消", "已退票", "已改签"};

            // 写入数据
            for (Order order : orders) {
                String line = String.format("%s\t%s\t%s\t%s\t%s\t%s\t%d\t%.2f\t%s\t%s\r\n",
                    order.getOrderNo(),
                    order.getUserId(),
                    order.getTrainCode(),
                    order.getFromStation(),
                    order.getToStation(),
                    order.getDepartureTime() != null ? order.getDepartureTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "",
                    order.getTicketCount(),
                    order.getTotalAmount().doubleValue(),
                    statusNames[order.getOrderStatus()] != null ? statusNames[order.getOrderStatus()] : "未知",
                    order.getCreateTime() != null ? order.getCreateTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : ""
                );
                bos.write(line.getBytes("UTF-8"));
            }

            bos.flush();
            bos.close();
        } catch (Exception e) {
            throw new RuntimeException("导出失败：" + e.getMessage(), e);
        }
    }
}
