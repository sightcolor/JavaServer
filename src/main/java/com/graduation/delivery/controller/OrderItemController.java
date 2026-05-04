package com.graduation.delivery.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.graduation.delivery.common.Result;
import com.graduation.delivery.entity.OrderItem;
import com.graduation.delivery.service.OrderItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/order-item")
public class OrderItemController {

    @Autowired
    private OrderItemService orderItemService;

    @GetMapping("/list/{orderId}")
    public Result<List<OrderItem>> getByOrderId(@PathVariable Long orderId) {
        LambdaQueryWrapper<OrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderItem::getOrderId, orderId);
        return Result.success(orderItemService.list(wrapper));
    }
}
