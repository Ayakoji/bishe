package com.station.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 创建订单请求 DTO
 */
@Data
public class CreateOrderRequest {

    /**
     * 车次 ID
     */
    @NotNull(message = "车次 ID 不能为空")
    private Long trainId;

    /**
     * 车次编号
     */
    @NotBlank(message = "车次编号不能为空")
    private String trainCode;

    /**
     * 乘车日期
     */
    @NotBlank(message = "乘车日期不能为空")
    private String trainDate;

    /**
     * 出发站
     */
    @NotBlank(message = "出发站不能为空")
    private String fromStation;

    /**
     * 到达站
     */
    @NotBlank(message = "到达站不能为空")
    private String toStation;

    /**
     * 座位类型
     */
    @NotNull(message = "座位类型不能为空")
    private Integer seatType;

    /**
     * 票价
     */
    @NotNull(message = "票价不能为空")
    private BigDecimal price;

    /**
     * 乘客列表
     */
    @NotNull(message = "乘客信息不能为空")
    private List<PassengerDTO> passengers;
}
