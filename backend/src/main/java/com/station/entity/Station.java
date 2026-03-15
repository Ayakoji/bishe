package com.station.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 站点实体
 */
@Data
@TableName("t_station")
public class Station {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String stationCode;

    private String stationName;

    private String province;

    private String city;

    private Integer status;

    private Integer sortOrder;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
