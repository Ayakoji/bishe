package com.station.dto;

import lombok.Data;

/**
 * 车次查询请求 DTO
 */
@Data
public class TrainQueryRequest {

    /**
     * 车次号
     */
    private String trainCode;

    /**
     * 始发站
     */
    private String startStation;

    /**
     * 终点站
     */
    private String endStation;

    /**
     * 车次类型 1-高铁 2-动车 3-普快 4-特快
     */
    private Integer trainType;

    /**
     * 状态 0-停运 1-运营中
     */
    private Integer status;
}
