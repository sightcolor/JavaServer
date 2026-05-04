package com.graduation.delivery.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.delivery.common.JwtUtils;
import com.graduation.delivery.common.Result;
import com.graduation.delivery.common.annotation.LogOperation;
import com.graduation.delivery.controller.dto.OrderDTO;
import com.graduation.delivery.controller.dto.OrderSubmitDTO;
import com.graduation.delivery.entity.Orders;
import com.graduation.delivery.service.OrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;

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
    public Result<Void> submitOrder(@RequestBody OrderDTO orderDTO, HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long currentCommanderId = JwtUtils.getUserId(token);
        if (currentCommanderId == null) {
            return Result.error(401, "请登录后操作");
        }
        
        ordersService.submitOrder(orderDTO, currentCommanderId);
        return Result.success();
    }

    /**
     * 2.1.1 团长批量带明细上报订单
     * @param orderSubmitDTO 传入上报商品列表及时间窗
     */
    @LogOperation(module = "订单管理", action = "团长明细下单聚合")
    @PostMapping("/order/with-items")
    public Result<Void> submitOrderWithItems(@RequestBody OrderSubmitDTO orderSubmitDTO, HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long currentCommanderId = JwtUtils.getUserId(token);
        if (currentCommanderId == null) {
            return Result.error(401, "请登录后操作");
        }
        
        ordersService.submitOrderWithItems(orderSubmitDTO, currentCommanderId);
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
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {

        String token = request.getHeader("Authorization");
        if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long currentCommanderId = JwtUtils.getUserId(token);
        if (currentCommanderId == null) {
            return Result.error(401, "请登录后操作");
        }
        
        return Result.success(ordersService.getOrderPageByCommander(currentCommanderId, page, size, status));
    }

    @Autowired
    private com.graduation.delivery.service.ProductService productService;

    /**
     * 团长获取所有商品列表
     */
    @GetMapping("/product/list")
    public Result<java.util.List<com.graduation.delivery.entity.Product>> getProductList(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long currentCommanderId = JwtUtils.getUserId(token);
        if (currentCommanderId == null) {
            return Result.error(401, "请登录后操作");
        }
        
        return Result.success(productService.list());
    }
}
