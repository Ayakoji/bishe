package com.station.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单详情实体
 */
@Data
@TableName("t_order_item")
public class OrderItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private String passengerName;

    private String passengerIdCard;

    private Integer passengerType;

    private BigDecimal ticketPrice;

    private Integer carriageNo;

    private String seatNo;

    private String ticketNo;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
