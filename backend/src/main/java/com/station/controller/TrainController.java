package com.station.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.station.common.Result;
import com.station.entity.Train;
import com.station.mapper.TrainMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 车次控制器
 */
@RestController
@RequestMapping("/train")
public class TrainController {

    @Autowired
    private TrainMapper trainMapper;

    /**
     * 查询车次列表
     */
    @GetMapping("/list")
    public Result<Page<Train>> getTrainList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String trainCode,
            @RequestParam(required = false) String startStation,
            @RequestParam(required = false) String endStation) {

        Page<Train> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Train> wrapper = new LambdaQueryWrapper<>();
        if (trainCode != null && !trainCode.isEmpty()) {
            wrapper.like(Train::getTrainCode, trainCode);
        }
        if (startStation != null && !startStation.isEmpty()) {
            wrapper.eq(Train::getStartStation, startStation);
        }
        if (endStation != null && !endStation.isEmpty()) {
            wrapper.eq(Train::getEndStation, endStation);
        }

        Page<Train> result = trainMapper.selectPage(page, wrapper);
        return Result.success(result);
    }

    /**
     * 查询车次详情
     */
    @GetMapping("/{id}")
    public Result<Train> getTrainDetail(@PathVariable Long id) {
        Train train = trainMapper.selectById(id);
        return Result.success(train);
    }

    /**
     * 添加车次
     */
    @PostMapping
    public Result<Boolean> addTrain(@RequestBody Train train) {
        int rows = trainMapper.insert(train);
        return Result.success(rows > 0);
    }

    /**
     * 更新车次
     */
    @PutMapping
    public Result<Boolean> updateTrain(@RequestBody Train train) {
        int rows = trainMapper.updateById(train);
        return Result.success(rows > 0);
    }

    /**
     * 删除车次
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteTrain(@PathVariable Long id) {
        int rows = trainMapper.deleteById(id);
        return Result.success(rows > 0);
    }

    /**
     * 批量生成测试车次数据
     */
    @PostMapping("/batch-generate")
    public Result<Map<String, Object>> batchGenerateTrains(@RequestBody Map<String, Object> params) {
        int count = params.get("count") != null ? ((Number) params.get("count")).intValue() : 10;
        List<String> trainTypes = params.get("trainTypes") != null ? (List<String>) params.get("trainTypes") : null;

        // 车次前缀与类型映射
        Map<String, Integer> prefixToType = new HashMap<>();
        prefixToType.put("G", 1); // 高铁
        prefixToType.put("D", 2); // 动车
        prefixToType.put("K", 3); // 普快
        prefixToType.put("Z", 4); // 特快
        prefixToType.put("T", 5); // 特快

        // 主要车站列表
        String[] stations = {
            "北京南", "上海虹桥", "广州南", "深圳北", "杭州东", "南京南",
            "武汉", "成都东", "重庆北", "西安北", "郑州东", "长沙南",
            "济南西", "合肥南", "南昌西", "福州", "厦门北", "贵阳北",
            "昆明南", "南宁东", "石家庄", "天津西", "沈阳北", "哈尔滨西"
        };

        // 车次前缀
        String[] prefixes;
        if (trainTypes != null && !trainTypes.isEmpty()) {
            prefixes = trainTypes.toArray(new String[0]);
        } else {
            prefixes = new String[]{"G", "D", "K", "Z", "T"};
        }

        Random random = new Random();
        int generatedCount = 0;

        for (int i = 0; i < count; i++) {
            try {
                Train train = new Train();

                // 生成车次号
                String prefix = prefixes[random.nextInt(prefixes.length)];
                int number = 100 + random.nextInt(8999); // 100-9999
                train.setTrainCode(prefix + number);

                // 设置车次类型
                train.setTrainType(prefixToType.get(prefix));

                // 生成起止站点（确保不同）
                int startIdx = random.nextInt(stations.length);
                int endIdx;
                do {
                    endIdx = random.nextInt(stations.length);
                } while (endIdx == startIdx);

                train.setStartStation(stations[startIdx]);
                train.setEndStation(stations[endIdx]);

                // 生成出发时间（6:00 - 22:00）
                int startHour = 6 + random.nextInt(17); // 6-22
                int startMinute = random.nextInt(60);
                LocalTime startTime = LocalTime.of(startHour, startMinute);
                train.setStartTime(startTime);

                // 生成到达时间（出发时间 + 1-12 小时）
                int durationHours = 1 + random.nextInt(12); // 1-12 小时
                int endHour = startHour + durationHours;
                int endMinute = random.nextInt(60);

                // 处理跨天情况
                if (endHour >= 24) {
                    endHour = endHour - 24;
                }
                LocalTime endTime = LocalTime.of(endHour, endMinute);
                train.setEndTime(endTime);

                // 设置时长（分钟）
                train.setDuration(durationHours * 60 + random.nextInt(60));

                // 设置状态（1-正常，0-停运）
                train.setStatus(random.nextInt(10) > 1 ? 1 : 0); // 90% 概率正常

                int rows = trainMapper.insert(train);
                if (rows > 0) {
                    generatedCount++;
                }
            } catch (Exception e) {
                e.printStackTrace();
                // 继续生成其他车次
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("generatedCount", generatedCount);
        result.put("requestedCount", count);

        return Result.success(result);
    }
}
