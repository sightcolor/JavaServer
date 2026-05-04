package com.graduation.delivery.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.graduation.delivery.controller.dto.OrderDTO;
import com.graduation.delivery.controller.vo.OrderPoolVO;
import com.graduation.delivery.entity.Orders;
import java.util.List;

public interface OrdersService extends IService<Orders> {
    /**
     * 获取待规划的订单池
     */
    List<OrderPoolVO> getPendingOrderPool();

    /**
     * 团长上报配送订单
     */
    void submitOrder(OrderDTO orderDTO, Long commanderId);

    /**
     * 团长批量带明细上报订单
     */
    void submitOrderWithItems(com.graduation.delivery.controller.dto.OrderSubmitDTO dto, Long commanderId);

    /**
     * 团长查询历史订单列表
     */
    Page<Orders> getOrderPageByCommander(Long commanderId, Integer page, Integer size, Integer status);
    
    /**
     * 管理员查询全部历史订单列表
     */
    Page<Orders> getOrderPageForAdmin(Integer page, Integer size, Integer status, String orderNo);
}
