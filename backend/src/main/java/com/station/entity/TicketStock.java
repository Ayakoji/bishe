package com.station.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 余票库存实体
 */
@Data
@TableName("t_ticket_stock")
public class TicketStock {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long trainId;

    private LocalDate trainDate;

    private String fromStation;

    private String toStation;

    private Integer seatType;

    private Integer totalStock;

    private Integer availableStock;

    private Integer lockedStock;

    private Integer soldStock;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
