package com.graduation.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.delivery.controller.dto.RouteAdjustDTO;
import com.graduation.delivery.controller.vo.RoutePlanVO;
import com.graduation.delivery.entity.Commander;
import com.graduation.delivery.entity.DeliveryRecord;
import com.graduation.delivery.entity.Orders;
import com.graduation.delivery.entity.RoutePlan;
import com.graduation.delivery.entity.Vehicle;
import com.graduation.delivery.mapper.CommanderMapper;
import com.graduation.delivery.mapper.DeliveryRecordMapper;
import com.graduation.delivery.mapper.OrdersMapper;
import com.graduation.delivery.mapper.RoutePlanMapper;
import com.graduation.delivery.mapper.VehicleMapper;
import com.graduation.delivery.service.RoutePlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class RoutePlanServiceImpl extends ServiceImpl<RoutePlanMapper, RoutePlan> implements RoutePlanService {

    @Autowired
    private VehicleMapper vehicleMapper;
    @Autowired
    private DeliveryRecordMapper deliveryRecordMapper;
    @Autowired
    private OrdersMapper ordersMapper;
    @Autowired
    private CommanderMapper commanderMapper;

    @Override
    public List<RoutePlanVO> getRoutePlansByBatchNo(String batchNo) {
        List<RoutePlanVO> result = new ArrayList<>();

        // 1. 查询批次下的所有规划
        LambdaQueryWrapper<RoutePlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoutePlan::getBatchNo, batchNo);
        List<RoutePlan> routePlans = this.list(wrapper);

        for (RoutePlan plan : routePlans) {
            RoutePlanVO vo = new RoutePlanVO();
            vo.setRoutePlanId(plan.getId());
            vo.setVehicleId(plan.getVehicleId());
            vo.setTotalDistance(plan.getTotalDistance());

            // 车辆信息
            Vehicle vehicle = vehicleMapper.selectById(plan.getVehicleId());
            if (vehicle != null) {
                vo.setPlateNo(vehicle.getPlateNo());
            }

            // 获取该规划的配送明细节点
            LambdaQueryWrapper<DeliveryRecord> recordWrapper = new LambdaQueryWrapper<>();
            recordWrapper.eq(DeliveryRecord::getRoutePlanId, plan.getId())
                         .orderByAsc(DeliveryRecord::getVisitSequence);
            List<DeliveryRecord> records = deliveryRecordMapper.selectList(recordWrapper);

            List<RoutePlanVO.NodeVO> nodeVOs = new ArrayList<>();
            for (DeliveryRecord record : records) {
                RoutePlanVO.NodeVO nodeVO = new RoutePlanVO.NodeVO();
                nodeVO.setRecordId(record.getId());
                nodeVO.setOrderId(record.getOrderId());
                nodeVO.setVisitSequence(record.getVisitSequence());
                nodeVO.setEta(record.getEta());

                // 订单信息
                Orders order = ordersMapper.selectById(record.getOrderId());
                if (order != null) {
                    nodeVO.setLng(order.getLng());
                    nodeVO.setLat(order.getLat());
                    
                    Commander commander = commanderMapper.selectById(order.getCommanderId());
                    if (commander != null) {
                        nodeVO.setCommunityName(commander.getCommunityName() != null ? commander.getCommunityName() : "");
                        nodeVO.setAddress(commander.getAddress() != null ? commander.getAddress() : "");
                    } else {
                        nodeVO.setCommunityName(""); 
                        nodeVO.setAddress("");
                    }
                }
                nodeVOs.add(nodeVO);
            }
            vo.setNodes(nodeVOs);
            result.add(vo);
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjustRoutePlan(RouteAdjustDTO adjustDTO) {
        // 微调记录的访问顺序
        List<RouteAdjustDTO.NodeAdjust> nodes = adjustDTO.getAdjustedNodes();
        if (nodes != null) {
            for (RouteAdjustDTO.NodeAdjust nodeAdjust : nodes) {
                DeliveryRecord record = new DeliveryRecord();
                record.setId(nodeAdjust.getRecordId());
                record.setVisitSequence(nodeAdjust.getNewSequence());
                deliveryRecordMapper.updateById(record);
            }
        }
    }
}
