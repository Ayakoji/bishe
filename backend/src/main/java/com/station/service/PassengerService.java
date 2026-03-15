package com.station.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.station.entity.Passenger;
import com.station.mapper.PassengerMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PassengerService {

    @Autowired
    private PassengerMapper passengerMapper;

    public List<Passenger> getPassengersByUserId(Long userId) {
        LambdaQueryWrapper<Passenger> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Passenger::getUserId, userId).orderByDesc(Passenger::getIsDefault);
        return passengerMapper.selectList(wrapper);
    }

    public Passenger getPassengerById(Long id) {
        return passengerMapper.selectById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean addPassenger(Passenger passenger) {
        // 如果是默认乘客，先将其他乘客设为非默认
        if (passenger.getIsDefault() == 1) {
            LambdaQueryWrapper<Passenger> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Passenger::getUserId, passenger.getUserId()).eq(Passenger::getIsDefault, 1);
            Passenger exist = passengerMapper.selectOne(wrapper);
            if (exist != null) {
                exist.setIsDefault(0);
                passengerMapper.updateById(exist);
            }
        }
        return passengerMapper.insert(passenger) > 0;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean updatePassenger(Passenger passenger) {
        if (passenger.getIsDefault() == 1) {
            LambdaQueryWrapper<Passenger> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Passenger::getUserId, passenger.getUserId())
                   .ne(Passenger::getId, passenger.getId())
                   .eq(Passenger::getIsDefault, 1);
            Passenger exist = passengerMapper.selectOne(wrapper);
            if (exist != null) {
                exist.setIsDefault(0);
                passengerMapper.updateById(exist);
            }
        }
        return passengerMapper.updateById(passenger) > 0;
    }

    public boolean deletePassenger(Long id) {
        return passengerMapper.deleteById(id) > 0;
    }
}
