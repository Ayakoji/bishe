package com.station.controller;

import com.station.common.Result;
import com.station.entity.Passenger;
import com.station.service.PassengerService;
import com.station.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 乘客控制器
 */
@RestController
@RequestMapping("/passenger")
public class PassengerController {

    @Autowired
    private PassengerService passengerService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 从请求头获取用户 ID
     */
    private Long getUserIdFromRequest(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);
            return jwtUtil.getUserId(token);
        }
        return null;
    }

    /**
     * 获取用户的乘客列表
     */
    @GetMapping("/list")
    public Result<List<Passenger>> getPassengerList(HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        if (userId == null) {
            return Result.error("用户未登录");
        }
        List<Passenger> passengers = passengerService.getPassengersByUserId(userId);
        return Result.success(passengers);
    }

    /**
     * 获取乘客详情
     */
    @GetMapping("/{id}")
    public Result<Passenger> getPassengerDetail(@PathVariable Long id) {
        Passenger passenger = passengerService.getPassengerById(id);
        return Result.success(passenger);
    }

    /**
     * 添加乘客
     */
    @PostMapping
    public Result<Boolean> addPassenger(@RequestBody Passenger passenger,
                                         HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        if (userId == null) {
            return Result.error("用户未登录");
        }
        passenger.setUserId(userId);
        boolean success = passengerService.addPassenger(passenger);
        return Result.success(success);
    }

    /**
     * 更新乘客
     */
    @PutMapping
    public Result<Boolean> updatePassenger(@RequestBody Passenger passenger) {
        boolean success = passengerService.updatePassenger(passenger);
        return Result.success(success);
    }

    /**
     * 删除乘客
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deletePassenger(@PathVariable Long id) {
        boolean success = passengerService.deletePassenger(id);
        return Result.success(success);
    }
}
