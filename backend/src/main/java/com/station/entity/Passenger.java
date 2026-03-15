package com.station.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 乘客实体
 */
@Data
@TableName("t_passenger")
public class Passenger {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String passengerName;

    private String idCard;

    private Integer passengerType;

    private String phone;

    private Integer isDefault;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
