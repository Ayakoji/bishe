package com.station.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.station.entity.Blacklist;
import org.apache.ibatis.annotations.Mapper;

/**
 * 黑名单 Mapper
 */
@Mapper
public interface BlacklistMapper extends BaseMapper<Blacklist> {
}
