package com.station.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.station.entity.TicketStock;
import org.apache.ibatis.annotations.Mapper;

/**
 * 余票库存 Mapper
 */
@Mapper
public interface TicketStockMapper extends BaseMapper<TicketStock> {

}
