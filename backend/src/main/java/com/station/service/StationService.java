package com.station.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.station.entity.Station;
import com.station.mapper.StationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StationService {

    @Autowired
    private StationMapper stationMapper;

    public Page<Station> getStationList(Integer pageNum, Integer pageSize, String stationName) {
        LambdaQueryWrapper<Station> wrapper = new LambdaQueryWrapper<>();
        if (stationName != null && !stationName.isEmpty()) {
            wrapper.like(Station::getStationName, stationName);
        }
        wrapper.orderByAsc(Station::getSortOrder);
        return stationMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    public List<Station> getAllStations() {
        LambdaQueryWrapper<Station> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Station::getStatus, 1).orderByAsc(Station::getSortOrder);
        return stationMapper.selectList(wrapper);
    }

    public Station getStationById(Long id) {
        return stationMapper.selectById(id);
    }

    public boolean addStation(Station station) {
        return stationMapper.insert(station) > 0;
    }

    public boolean updateStation(Station station) {
        return stationMapper.updateById(station) > 0;
    }

    public boolean deleteStation(Long id) {
        return stationMapper.deleteById(id) > 0;
    }
}
