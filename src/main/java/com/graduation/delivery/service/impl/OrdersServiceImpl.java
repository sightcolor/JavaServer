package com.graduation.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.delivery.controller.vo.OrderPoolVO;
import com.graduation.delivery.entity.Commander;
import com.graduation.delivery.entity.Orders;
import com.graduation.delivery.mapper.CommanderMapper;
import com.graduation.delivery.mapper.OrdersMapper;
import com.graduation.delivery.service.OrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrdersServiceImpl extends ServiceImpl<OrdersMapper, Orders> implements OrdersService {

    @Autowired
    private CommanderMapper commanderMapper;

    @Override
    public List<OrderPoolVO> getPendingOrderPool() {
        // 1. 查询状态为 0 (待规划) 的订单
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getStatus, 0);
        List<Orders> ordersList = this.list(wrapper);

        if (ordersList.isEmpty()) {
            return new ArrayList<>();
        }

        // 2. 批量查询关联的团长信息
        List<Long> commanderIds = ordersList.stream().map(Orders::getCommanderId).distinct().collect(Collectors.toList());
        List<Commander> commanders = commanderMapper.selectBatchIds(commanderIds);
        Map<Long, Commander> commanderMap = commanders.stream().collect(Collectors.toMap(Commander::getId, c -> c));

        // 3. 组装VO
        List<OrderPoolVO> resultList = new ArrayList<>();
        for (Orders order : ordersList) {
            OrderPoolVO vo = new OrderPoolVO();
            vo.setOrderId(order.getId());
            vo.setDemandWeight(order.getDemandWeight());
            vo.setLng(order.getLng());
            vo.setLat(order.getLat());
            vo.setWindowStartTime(order.getWindowStartTime());
            vo.setWindowEndTime(order.getWindowEndTime());

            Commander commander = commanderMap.get(order.getCommanderId());
            if (commander != null) {
                vo.setCommanderName(commander.getRealName());
                vo.setCommunityName(commander.getCommunityName());
            }

            resultList.add(vo);
        }

        return resultList;
    }
}
