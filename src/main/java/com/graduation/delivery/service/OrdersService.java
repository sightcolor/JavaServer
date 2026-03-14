package com.graduation.delivery.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.graduation.delivery.controller.vo.OrderPoolVO;
import com.graduation.delivery.entity.Orders;
import java.util.List;

public interface OrdersService extends IService<Orders> {
    /**
     * 获取待规划的订单池
     */
    List<OrderPoolVO> getPendingOrderPool();
}
