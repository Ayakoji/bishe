package com.station.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.station.entity.Train;
import org.apache.ibatis.annotations.Mapper;

/**
 * 车次 Mapper
 */
@Mapper
public interface TrainMapper extends BaseMapper<Train> {

}
