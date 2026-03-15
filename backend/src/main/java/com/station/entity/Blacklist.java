package com.station.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 黑名单实体
 */
@Data
@TableName("t_blacklist")
public class Blacklist {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String username;

    private String reason;

    private String operator;

    private LocalDateTime expireTime;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
