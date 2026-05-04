package com.graduation.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.delivery.controller.dto.OrderDTO;
import com.graduation.delivery.controller.vo.OrderPoolVO;
import com.graduation.delivery.controller.dto.OrderSubmitDTO;
import com.graduation.delivery.controller.dto.OrderItemDTO;
import com.graduation.delivery.entity.Commander;
import com.graduation.delivery.entity.Orders;
import com.graduation.delivery.entity.OrderItem;
import com.graduation.delivery.entity.Product;
import com.graduation.delivery.mapper.CommanderMapper;
import com.graduation.delivery.mapper.OrdersMapper;
import com.graduation.delivery.mapper.ProductMapper;
import com.graduation.delivery.service.OrderItemService;
import com.graduation.delivery.service.OrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrdersServiceImpl extends ServiceImpl<OrdersMapper, Orders> implements OrdersService {

    @Autowired
    private CommanderMapper commanderMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private OrderItemService orderItemService;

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

    @Override
    public void submitOrder(OrderDTO orderDTO, Long commanderId) {
        Orders orders = new Orders();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        orders.setOrderNo("ORD" + sdf.format(new Date()) + "-" + UUID.randomUUID().toString().substring(0, 4));
        orders.setCommanderId(commanderId);
        orders.setDemandWeight(orderDTO.getDemandWeight());
        orders.setWindowStartTime(orderDTO.getWindowStartTime());
        orders.setWindowEndTime(orderDTO.getWindowEndTime());
        orders.setRemark(orderDTO.getRemark());
        
        // 优先使用前端传来的自定义自选坐标，如果没有则默认使用团长注册坐标兜底
        if (orderDTO.getLongitude() != null && orderDTO.getLatitude() != null) {
            orders.setLng(orderDTO.getLongitude());
            orders.setLat(orderDTO.getLatitude());
        } else {
            Commander commander = commanderMapper.selectById(commanderId);
            if (commander != null) {
                orders.setLng(commander.getLongitude());
                orders.setLat(commander.getLatitude());
            } else {
                throw new com.graduation.delivery.common.BusinessException("未查询到关联的团长信息");
            }
        }
        
        orders.setStatus(0); // 默认待规划
        orders.setCreateTime(new Date());

        this.save(orders);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitOrderWithItems(OrderSubmitDTO dto, Long commanderId) {
        BigDecimal totalDemandWeight = BigDecimal.ZERO;
        List<OrderItem> orderItemsToSave = new ArrayList<>();
        
        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            for (OrderItemDTO itemDto : dto.getItems()) {
                Product product = productMapper.selectById(itemDto.getProductId());
                if (product == null) {
                    throw new com.graduation.delivery.common.BusinessException("商品ID " + itemDto.getProductId() + " 不存在");
                }
                
                // 计算小计重量: sub_weight = product.unit_weight * quantity
                BigDecimal subWeight = product.getUnitWeight().multiply(new BigDecimal(itemDto.getQuantity()));
                totalDemandWeight = totalDemandWeight.add(subWeight);
                
                OrderItem orderItem = new OrderItem();
                orderItem.setProductId(product.getId());
                orderItem.setQuantity(itemDto.getQuantity());
                orderItem.setSubWeight(subWeight);
                orderItemsToSave.add(orderItem);
            }
        }
        
        Orders orders = new Orders();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        orders.setOrderNo("ORD" + sdf.format(new Date()) + "-" + UUID.randomUUID().toString().substring(0, 4));
        orders.setCommanderId(commanderId);
        orders.setDemandWeight(totalDemandWeight);
        orders.setWindowStartTime(dto.getWindowStartTime());
        orders.setWindowEndTime(dto.getWindowEndTime());
        orders.setRemark(dto.getRemark());
        
        if (dto.getLongitude() != null && dto.getLatitude() != null) {
            orders.setLng(dto.getLongitude());
            orders.setLat(dto.getLatitude());
        } else {
            Commander commander = commanderMapper.selectById(commanderId);
            if (commander != null) {
                orders.setLng(commander.getLongitude());
                orders.setLat(commander.getLatitude());
            } else {
                throw new com.graduation.delivery.common.BusinessException("未查询到关联的团长信息");
            }
        }
        
        orders.setStatus(0); // 默认待规划
        orders.setCreateTime(new Date());

        this.save(orders);
        
        // 绑定主订单ID并批量保存明细
        if (!orderItemsToSave.isEmpty()) {
            for (OrderItem item : orderItemsToSave) {
                item.setOrderId(orders.getId());
            }
            orderItemService.saveBatch(orderItemsToSave);
        }
    }

    @Override
    public Page<Orders> getOrderPageByCommander(Long commanderId, Integer page, Integer size, Integer status) {
        Page<Orders> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getCommanderId, commanderId);
        if (status != null) {
            wrapper.eq(Orders::getStatus, status);
        }
        wrapper.orderByDesc(Orders::getCreateTime);

        return this.page(pageParam, wrapper);
    }
    
    @Override
    public Page<Orders> getOrderPageForAdmin(Integer page, Integer size, Integer status, String orderNo) {
        Page<Orders> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Orders::getStatus, status);
        }
        if (orderNo != null && !orderNo.trim().isEmpty()) {
            wrapper.like(Orders::getOrderNo, orderNo);
        }
        wrapper.orderByDesc(Orders::getCreateTime);
        return this.page(pageParam, wrapper);
    }
}
