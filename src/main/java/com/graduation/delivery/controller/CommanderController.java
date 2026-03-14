package com.graduation.delivery.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.delivery.common.Result;
import com.graduation.delivery.controller.dto.OrderDTO;
import com.graduation.delivery.entity.Orders;
import com.graduation.delivery.service.OrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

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

        Orders orders = new Orders();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        orders.setOrderNo("ORD" + sdf.format(new Date()) + "-" + UUID.randomUUID().toString().substring(0, 4));
        orders.setCommanderId(currentCommanderId);
        orders.setDemandWeight(orderDTO.getDemandWeight());
        orders.setWindowStartTime(orderDTO.getWindowStartTime());
        orders.setWindowEndTime(orderDTO.getWindowEndTime());
        orders.setRemark(orderDTO.getRemark());
        
        // 模拟填写经纬度（实际中应该从commander表中查出坐标后填充）
        orders.setLng(new BigDecimal("116.397428"));
        orders.setLat(new BigDecimal("39.90923"));
        orders.setStatus(0); // 默认待规划
        orders.setCreateTime(new Date());

        ordersService.save(orders);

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

        Page<Orders> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getCommanderId, currentCommanderId);
        if (status != null) {
            wrapper.eq(Orders::getStatus, status);
        }
        wrapper.orderByDesc(Orders::getCreateTime);

        Page<Orders> resultPage = ordersService.page(pageParam, wrapper);
        return Result.success(resultPage);
    }
}
