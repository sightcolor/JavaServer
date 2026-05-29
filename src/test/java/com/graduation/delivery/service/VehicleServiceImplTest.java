package com.graduation.delivery.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.delivery.entity.Vehicle;
import com.graduation.delivery.mapper.VehicleMapper;
import com.graduation.delivery.service.impl.VehicleServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

@ExtendWith(MockitoExtension.class)
public class VehicleServiceImplTest {

    @Mock
    private VehicleMapper vehicleMapper;

    @InjectMocks
    private VehicleServiceImpl vehicleService;

    @Test
    public void testGetVehiclePage() {
        VehicleServiceImpl spyService = spy(vehicleService);

        Page<Vehicle> page = new Page<>();
        page.setRecords(Arrays.asList(new Vehicle()));

        doReturn(page).when(spyService).page(any(Page.class), any(LambdaQueryWrapper.class));

        Page<Vehicle> result = spyService.getVehiclePage(1, 10, "京A", "张三", 1);
        assertEquals(1, result.getRecords().size());
    }
}
