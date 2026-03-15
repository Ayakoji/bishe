package com.station.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 票价实体
 */
@Data
@TableName("t_ticket_price")
public class TicketPrice {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long trainId;

    private String fromStation;

    private String toStation;

    private Integer seatType;

    private BigDecimal price;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
