package com.graduation.delivery.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.delivery.common.BusinessException;
import com.graduation.delivery.controller.dto.OrderDTO;
import com.graduation.delivery.controller.dto.OrderItemDTO;
import com.graduation.delivery.controller.dto.OrderSubmitDTO;
import com.graduation.delivery.controller.vo.OrderPoolVO;
import com.graduation.delivery.entity.Commander;
import com.graduation.delivery.entity.Orders;
import com.graduation.delivery.entity.Product;
import com.graduation.delivery.mapper.CommanderMapper;
import com.graduation.delivery.mapper.OrdersMapper;
import com.graduation.delivery.mapper.ProductMapper;
import com.graduation.delivery.service.impl.OrdersServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrdersServiceImplTest {

    @Mock
    private OrdersMapper ordersMapper;

    @Mock
    private CommanderMapper commanderMapper;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private OrderItemService orderItemService;

    @InjectMocks
    private OrdersServiceImpl ordersService;

    @Test
    public void testGetPendingOrderPool() {
        Orders order = new Orders();
        order.setId(1L);
        order.setCommanderId(100L);
        order.setStatus(0);
        
        // Mocking ServiceImpl's list method using a spy or just assuming we can't easily mock `list` directly without a spy.
        // Actually since list() is a method of ServiceImpl which calls baseMapper, it's safer to spy or just test a method that doesn't use `this.list`.
        // Let's use a spy for ordersService to mock `list`
        OrdersServiceImpl spyService = spy(ordersService);
        doReturn(Arrays.asList(order)).when(spyService).list(any(LambdaQueryWrapper.class));

        Commander commander = new Commander();
        commander.setId(100L);
        commander.setRealName("Test Commander");

        when(commanderMapper.selectBatchIds(anyList())).thenReturn(Arrays.asList(commander));

        List<OrderPoolVO> result = spyService.getPendingOrderPool();
        assertEquals(1, result.size());
        assertEquals("Test Commander", result.get(0).getCommanderName());
    }

    @Test
    public void testSubmitOrder() {
        OrderDTO dto = new OrderDTO();
        dto.setDemandWeight(new BigDecimal("10.5"));
        dto.setWindowStartTime(new Date());
        dto.setWindowEndTime(new Date());

        Commander commander = new Commander();
        commander.setId(1L);
        commander.setLongitude(new BigDecimal("116.3"));
        commander.setLatitude(new BigDecimal("39.9"));

        when(commanderMapper.selectById(1L)).thenReturn(commander);

        OrdersServiceImpl spyService = spy(ordersService);
        doReturn(true).when(spyService).save(any(Orders.class));

        spyService.submitOrder(dto, 1L);

        verify(spyService, times(1)).save(any(Orders.class));
    }

    @Test
    public void testSubmitOrderWithItems() {
        OrderSubmitDTO dto = new OrderSubmitDTO();
        dto.setWindowStartTime(new Date());
        dto.setWindowEndTime(new Date());
        
        OrderItemDTO itemDTO = new OrderItemDTO();
        itemDTO.setProductId(10L);
        itemDTO.setQuantity(2);
        dto.setItems(Arrays.asList(itemDTO));

        Product product = new Product();
        product.setId(10L);
        product.setUnitWeight(new BigDecimal("2.5"));

        when(productMapper.selectById(10L)).thenReturn(product);

        Commander commander = new Commander();
        commander.setId(1L);
        commander.setLongitude(new BigDecimal("116.3"));
        commander.setLatitude(new BigDecimal("39.9"));

        when(commanderMapper.selectById(1L)).thenReturn(commander);

        OrdersServiceImpl spyService = spy(ordersService);
        doReturn(true).when(spyService).save(any(Orders.class));
        when(orderItemService.saveBatch(anyList())).thenReturn(true);

        spyService.submitOrderWithItems(dto, 1L);

        verify(spyService, times(1)).save(any(Orders.class));
        verify(orderItemService, times(1)).saveBatch(anyList());
    }
}
