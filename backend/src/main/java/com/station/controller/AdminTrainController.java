package com.station.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.station.common.Result;
import com.station.dto.TrainQueryRequest;
import com.station.entity.Train;
import com.station.service.TrainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 车次控制器
 */
@RestController
@RequestMapping("/admin/train")
public class AdminTrainController {

    @Autowired
    private TrainService trainService;

    /**
     * 分页查询车次
     */
    @GetMapping("/list")
    public Result<Page<Train>> getTrainList(
            TrainQueryRequest request,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        Page<Train> page = trainService.queryTrains(request, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 获取车次详情
     */
    @GetMapping("/{id}")
    public Result<Train> getTrainDetail(@PathVariable Long id) {
        Train train = trainService.getTrainById(id);
        return Result.success(train);
    }

    /**
     * 添加车次
     */
    @PostMapping
    public Result<Boolean> addTrain(@RequestBody Train train) {
        boolean success = trainService.addTrain(train);
        return Result.success(success);
    }

    /**
     * 更新车次
     */
    @PutMapping
    public Result<Boolean> updateTrain(@RequestBody Train train) {
        boolean success = trainService.updateTrain(train);
        return Result.success(success);
    }

    /**
     * 删除车次
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteTrain(@PathVariable Long id) {
        boolean success = trainService.deleteTrain(id);
        return Result.success(success);
    }

    /**
     * 获取所有运营中的车次
     */
    @GetMapping("/active")
    public Result<List<Train>> getActiveTrains() {
        List<Train> trains = trainService.getActiveTrains();
        return Result.success(trains);
    }
}
