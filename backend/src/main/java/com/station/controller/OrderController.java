package com.station.controller;

import com.station.common.Result;
import com.station.dto.CreateOrderRequest;
import com.station.entity.Blacklist;
import com.station.entity.Order;
import com.station.service.BlacklistService;
import com.station.service.OrderService;
import com.station.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private BlacklistService blacklistService;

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
        // 兼容 X-User-Id 请求头
        String userIdHeader = request.getHeader("X-User-Id");
        if (userIdHeader != null) {
            return Long.parseLong(userIdHeader);
        }
        return null;
    }

    /**
     * 从请求头获取用户名
     */
    private String getUsernameFromRequest(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);
            return jwtUtil.getUsername(token);
        }
        return null;
    }

    /**
     * 创建订单
     */
    @PostMapping
    public Result<Order> createOrder(@Valid @RequestBody CreateOrderRequest request,
                                     HttpServletRequest httpRequest) {
        Long userId = getUserIdFromRequest(httpRequest);
        if (userId == null) {
            return Result.error("用户未登录");
        }

        // 获取用户名并检查是否在黑名单中
        String username = getUsernameFromRequest(httpRequest);
        if (username != null && blacklistService.isInBlacklistByUsername(username)) {
            Blacklist blacklist = blacklistService.getBlacklistByUsername(username);
            return Result.error("您已被列入黑名单，无法购票。原因：" + blacklist.getReason());
        }

        Order order = orderService.createOrder(request, userId);
        return Result.success(order);
    }

    /**
     * 支付订单
     */
    @PostMapping("/{orderNo}/pay")
    public Result<Void> payOrder(@PathVariable String orderNo,
                                 @RequestParam Integer paymentMethod) {
        orderService.payOrder(orderNo, paymentMethod);
        return Result.success();
    }

    /**
     * 取消订单
     */
    @PostMapping("/{orderNo}/cancel")
    public Result<Void> cancelOrder(@PathVariable String orderNo,
                                    @RequestParam(required = false) String reason) {
        orderService.cancelOrder(orderNo, reason);
        return Result.success();
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/{orderNo}")
    public Result<Order> getOrderDetail(@PathVariable String orderNo) {
        Order order = orderService.getOrderDetail(orderNo);
        return Result.success(order);
    }

    /**
     * 获取用户订单列表
     */
    @GetMapping("/list")
    public Result<List<Order>> getUserOrders(HttpServletRequest request,
                                             @RequestParam(required = false) Integer status) {
        Long userId = getUserIdFromRequest(request);
        if (userId == null) {
            return Result.error("用户未登录");
        }
        // 添加日志，方便调试
        System.out.println("=== 获取用户订单列表，userId: " + userId);
        List<Order> orders = orderService.getUserOrders(userId, status);
        System.out.println("=== 查询到 " + orders.size() + " 条订单");
        return Result.success(orders);
    }

    /**
     * 后台管理 - 获取所有订单列表（分页）
     */
    @GetMapping("/admin/all")
    public Result<List<Order>> getAllOrders(@RequestParam(required = false) Integer status) {
        List<Order> orders = orderService.getAllOrders(status);
        return Result.success(orders);
    }

    /**
     * 退票申请
     */
    @PostMapping("/{orderNo}/refund")
    public Result<Void> refundOrder(@PathVariable String orderNo,
                                    @RequestParam Integer refundType,
                                    @RequestParam(required = false) String reason) {
        orderService.refundOrder(orderNo, refundType, reason);
        return Result.success();
    }

    /**
     * 改签申请
     */
    @PostMapping("/{orderNo}/change")
    public Result<Void> changeOrder(@PathVariable String orderNo,
                                    @RequestParam Long newTrainId,
                                    @RequestParam String newTrainDate,
                                    @RequestParam String newFromStation,
                                    @RequestParam String newToStation,
                                    @RequestParam Integer newSeatType) {
        orderService.changeOrder(orderNo, newTrainId, newTrainDate, newFromStation, newToStation, newSeatType);
        return Result.success();
    }

    /**
     * 导出订单数据为 Excel
     */
    @GetMapping("/export")
    public void exportOrders(HttpServletResponse response,
                             @RequestParam(required = false) Integer status,
                             HttpServletRequest request) throws IOException {
        // 验证管理员权限
        Long userId = getUserIdFromRequest(request);
        if (userId == null) {
            response.setContentType("application/json;charset=utf-8");
            response.getWriter().write("{\"code\":401,\"message\":\"用户未登录\"}");
            return;
        }

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("订单数据", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        orderService.exportOrders(response, status);
    }
}
