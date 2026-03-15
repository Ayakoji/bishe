package com.station.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.station.dto.TrainQueryRequest;
import com.station.entity.Train;
import com.station.mapper.TrainMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 车次服务
 */
@Service
public class TrainService {

    @Autowired
    private TrainMapper trainMapper;

    /**
     * 分页查询车次
     */
    public Page<Train> queryTrains(TrainQueryRequest request, Integer pageNum, Integer pageSize) {
        Page<Train> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Train> wrapper = new LambdaQueryWrapper<>();
        if (request.getTrainCode() != null && !request.getTrainCode().isEmpty()) {
            wrapper.like(Train::getTrainCode, request.getTrainCode());
        }
        if (request.getStartStation() != null && !request.getStartStation().isEmpty()) {
            wrapper.eq(Train::getStartStation, request.getStartStation());
        }
        if (request.getEndStation() != null && !request.getEndStation().isEmpty()) {
            wrapper.eq(Train::getEndStation, request.getEndStation());
        }
        if (request.getTrainType() != null) {
            wrapper.eq(Train::getTrainType, request.getTrainType());
        }
        if (request.getStatus() != null) {
            wrapper.eq(Train::getStatus, request.getStatus());
        }

        return trainMapper.selectPage(page, wrapper);
    }

    /**
     * 获取车次详情
     */
    public Train getTrainById(Long id) {
        return trainMapper.selectById(id);
    }

    /**
     * 添加车次
     */
    public boolean addTrain(Train train) {
        return trainMapper.insert(train) > 0;
    }

    /**
     * 更新车次
     */
    public boolean updateTrain(Train train) {
        return trainMapper.updateById(train) > 0;
    }

    /**
     * 删除车次
     */
    public boolean deleteTrain(Long id) {
        return trainMapper.deleteById(id) > 0;
    }

    /**
     * 获取所有运营中的车次
     */
    public List<Train> getActiveTrains() {
        LambdaQueryWrapper<Train> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Train::getStatus, 1);
        return trainMapper.selectList(wrapper);
    }
}
