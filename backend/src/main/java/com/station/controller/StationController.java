package com.station.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.station.common.Result;
import com.station.entity.Station;
import com.station.service.StationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 站点控制器
 */
@RestController
@RequestMapping("/admin/station")
public class StationController {

    @Autowired
    private StationService stationService;

    /**
     * 分页查询站点
     */
    @GetMapping("/list")
    public Result<Page<Station>> getStationList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String stationName) {
        Page<Station> page = stationService.getStationList(pageNum, pageSize, stationName);
        return Result.success(page);
    }

    /**
     * 获取所有启用站点
     */
    @GetMapping("/all")
    public Result<List<Station>> getAllStations() {
        List<Station> stations = stationService.getAllStations();
        return Result.success(stations);
    }

    /**
     * 获取站点详情
     */
    @GetMapping("/{id}")
    public Result<Station> getStationDetail(@PathVariable Long id) {
        Station station = stationService.getStationById(id);
        return Result.success(station);
    }

    /**
     * 添加站点
     */
    @PostMapping
    public Result<Boolean> addStation(@RequestBody Station station) {
        boolean success = stationService.addStation(station);
        return Result.success(success);
    }

    /**
     * 更新站点
     */
    @PutMapping
    public Result<Boolean> updateStation(@RequestBody Station station) {
        boolean success = stationService.updateStation(station);
        return Result.success(success);
    }

    /**
     * 删除站点
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteStation(@PathVariable Long id) {
        boolean success = stationService.deleteStation(id);
        return Result.success(success);
    }
}
