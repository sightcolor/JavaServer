package com.graduation.delivery.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.delivery.common.Result;
import com.graduation.delivery.controller.dto.OrderDTO;
import com.graduation.delivery.entity.Orders;
import com.graduation.delivery.service.OrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 模块二：团长端核心业务 (Commander)
 */
@RestController
@RequestMapping("/api/commander")
public class CommanderController {

    @Autowired
    private OrdersService ordersService;

    /**
     * 2.1 团长上报配送订单
     * @param orderDTO 传入上报重量及时间窗
     */
    @PostMapping("/order")
    public Result<Void> submitOrder(@RequestBody OrderDTO orderDTO) {
        // 从Token获取当前用户ID (这里演示假设登录态解析出 commanderId=1)
        Long currentCommanderId = 1L;
        ordersService.submitOrder(orderDTO, currentCommanderId);
        return Result.success();
    }

    /**
     * 2.2 团长查询历史订单列表
     * @param page 页码
     * @param size 每页显示数量
     * @param status 订单状态
     */
    @GetMapping("/order/page")
    public Result<Page<Orders>> getOrderPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {

        Long currentCommanderId = 1L; // 从Token获取
        return Result.success(ordersService.getOrderPageByCommander(currentCommanderId, page, size, status));
    }
}
