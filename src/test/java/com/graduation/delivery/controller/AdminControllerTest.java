package com.graduation.delivery.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.delivery.common.Result;
import com.graduation.delivery.controller.dto.DispatchTriggerDTO;
import com.graduation.delivery.controller.vo.OrderPoolVO;
import com.graduation.delivery.entity.Vehicle;
import com.graduation.delivery.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AdminControllerTest {

    @Mock
    private VehicleService vehicleService;

    @Mock
    private OrdersService ordersService;

    @Mock
    private AlgoDispatchService algoDispatchService;

    @Mock
    private RoutePlanService routePlanService;

    @Mock
    private CommanderService commanderService;

    @Mock
    private SysAdminService sysAdminService;

    @Mock
    private DepotService depotService;

    @InjectMocks
    private AdminController adminController;

    @Test
    public void testGetOrderPool() {
        OrderPoolVO vo = new OrderPoolVO();
        vo.setOrderId(1L);
        vo.setCommanderName("Test Commander");
        
        Mockito.when(ordersService.getPendingOrderPool()).thenReturn(Arrays.asList(vo));

        Result<List<OrderPoolVO>> result = adminController.getOrderPool();
        
        assertEquals(200, result.getCode());
        assertEquals(1, result.getData().size());
        assertEquals(1L, result.getData().get(0).getOrderId());
    }

    @Test
    public void testAddVehicle() {
        Vehicle vehicle = new Vehicle();
        vehicle.setPlateNo("京A88888");

        Mockito.when(vehicleService.save(any(Vehicle.class))).thenReturn(true);

        Result<Void> result = adminController.addVehicle(vehicle);
        
        assertEquals(200, result.getCode());
    }

    @Test
    public void testTriggerAiDispatchUnauthorized() {
        DispatchTriggerDTO dto = new DispatchTriggerDTO();
        dto.setOrderIds(Arrays.asList(1L));
        dto.setVehicleIds(Arrays.asList(1L));

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("Authorization")).thenReturn(null);

        Result<Map<String, String>> result = adminController.triggerAiDispatch(dto, request);
        
        assertEquals(401, result.getCode());
    }
}
