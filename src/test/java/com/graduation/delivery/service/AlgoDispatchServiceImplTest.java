package com.graduation.delivery.service;

import com.graduation.delivery.common.BusinessException;
import com.graduation.delivery.controller.dto.DispatchTriggerDTO;
import com.graduation.delivery.entity.Depot;
import com.graduation.delivery.entity.Orders;
import com.graduation.delivery.entity.Vehicle;
import com.graduation.delivery.mapper.OrdersMapper;
import com.graduation.delivery.mapper.VehicleMapper;
import com.graduation.delivery.service.impl.AlgoDispatchServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AlgoDispatchServiceImplTest {

    @Mock
    private OrdersMapper ordersMapper;

    @Mock
    private VehicleMapper vehicleMapper;

    @Mock
    private RoutePlanService routePlanService;

    @Mock
    private DeliveryRecordService deliveryRecordService;

    @Mock
    private DepotService depotService;

    @InjectMocks
    private AlgoDispatchServiceImpl algoDispatchService;

    @BeforeEach
    public void setup() {
        ReflectionTestUtils.setField(algoDispatchService, "pythonAlgoUrl", "http://localhost:8000/api/dispatch");
    }

    @Test
    public void testDispatchThrowsExceptionOnConnectionRefused() {
        DispatchTriggerDTO dto = new DispatchTriggerDTO();
        dto.setOrderIds(Arrays.asList(1L, 2L));
        dto.setVehicleIds(Arrays.asList(10L));

        Orders order1 = new Orders();
        order1.setId(1L);
        order1.setLng(new BigDecimal("116.3"));
        order1.setLat(new BigDecimal("39.9"));
        order1.setDemandWeight(new BigDecimal("10.5"));
        order1.setWindowStartTime(new Date());
        order1.setWindowEndTime(new Date(System.currentTimeMillis() + 3600000));

        Vehicle vehicle1 = new Vehicle();
        vehicle1.setId(10L);
        vehicle1.setMaxCapacity(new BigDecimal("500"));

        Depot depot = new Depot();
        depot.setLng(new BigDecimal("116.0"));
        depot.setLat(new BigDecimal("39.0"));

        when(ordersMapper.selectBatchIds(anyList())).thenReturn(Arrays.asList(order1));
        when(vehicleMapper.selectBatchIds(anyList())).thenReturn(Arrays.asList(vehicle1));
        when(depotService.getDepot()).thenReturn(depot);

        // This will attempt to hit localhost:8000 which will fail and throw BusinessException
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            algoDispatchService.dispatch(dto);
        });

        assertTrue(exception.getMessage().contains("算法服务调用异常"));
    }
}
