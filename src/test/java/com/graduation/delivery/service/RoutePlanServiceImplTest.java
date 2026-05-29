package com.graduation.delivery.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import com.graduation.delivery.mapper.VehicleMapper;
import com.graduation.delivery.service.impl.RoutePlanServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RoutePlanServiceImplTest {

    @Mock
    private VehicleMapper vehicleMapper;

    @Mock
    private DeliveryRecordMapper deliveryRecordMapper;

    @Mock
    private OrdersMapper ordersMapper;

    @Mock
    private CommanderMapper commanderMapper;

    @InjectMocks
    private RoutePlanServiceImpl routePlanService;

    @Test
    public void testGetRoutePlansByBatchNo() {
        RoutePlan plan = new RoutePlan();
        plan.setId(1L);
        plan.setVehicleId(10L);
        plan.setTotalDistance(new BigDecimal("15.5"));

        RoutePlanServiceImpl spyService = spy(routePlanService);
        doReturn(Arrays.asList(plan)).when(spyService).list(any(LambdaQueryWrapper.class));

        Vehicle vehicle = new Vehicle();
        vehicle.setPlateNo("京A12345");
        when(vehicleMapper.selectById(10L)).thenReturn(vehicle);

        DeliveryRecord record = new DeliveryRecord();
        record.setId(100L);
        record.setOrderId(200L);
        record.setVisitSequence(1);
        record.setEta(new Date());
        when(deliveryRecordMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(record));

        Orders order = new Orders();
        order.setLng(new BigDecimal("116.3"));
        order.setLat(new BigDecimal("39.9"));
        order.setCommanderId(300L);
        when(ordersMapper.selectById(200L)).thenReturn(order);

        Commander commander = new Commander();
        commander.setCommunityName("Test Community");
        commander.setAddress("Test Address");
        when(commanderMapper.selectById(300L)).thenReturn(commander);

        List<RoutePlanVO> result = spyService.getRoutePlansByBatchNo("BATCH123");
        assertEquals(1, result.size());
        assertEquals("京A12345", result.get(0).getPlateNo());
        assertEquals(1, result.get(0).getNodes().size());
        assertEquals("Test Community", result.get(0).getNodes().get(0).getCommunityName());
    }

    @Test
    public void testAdjustRoutePlan() {
        RouteAdjustDTO dto = new RouteAdjustDTO();
        RouteAdjustDTO.NodeAdjust node1 = new RouteAdjustDTO.NodeAdjust();
        node1.setRecordId(100L);
        node1.setNewSequence(2);
        dto.setAdjustedNodes(Arrays.asList(node1));

        when(deliveryRecordMapper.updateById(any(DeliveryRecord.class))).thenReturn(1);

        routePlanService.adjustRoutePlan(dto);
        verify(deliveryRecordMapper, times(1)).updateById(any(DeliveryRecord.class));
    }
}
