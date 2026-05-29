package com.graduation.delivery.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.delivery.common.Result;
import com.graduation.delivery.controller.dto.OrderDTO;
import com.graduation.delivery.controller.dto.OrderSubmitDTO;
import com.graduation.delivery.entity.Orders;
import com.graduation.delivery.entity.Product;
import com.graduation.delivery.service.OrdersService;
import com.graduation.delivery.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CommanderControllerTest {

    @Mock
    private OrdersService ordersService;

    @Mock
    private ProductService productService;

    @InjectMocks
    private CommanderController commanderController;

    @Test
    public void testSubmitOrder() {
        OrderDTO orderDTO = new OrderDTO();
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("Authorization")).thenReturn("Bearer token");
        Result<Void> result = commanderController.submitOrder(orderDTO, request);
        assertEquals(401, result.getCode());
    }

    @Test
    public void testSubmitOrderWithItems() {
        OrderSubmitDTO dto = new OrderSubmitDTO();
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("Authorization")).thenReturn("Bearer token");
        Result<Void> result = commanderController.submitOrderWithItems(dto, request);
        assertEquals(401, result.getCode());
    }

    @Test
    public void testGetOrderPage() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("Authorization")).thenReturn("Bearer token");
        Result<Page<Orders>> result = commanderController.getOrderPage(1, 10, 0, request);
        assertEquals(401, result.getCode());
    }

    @Test
    public void testGetProductList() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("Authorization")).thenReturn("Bearer token");
        Result<List<Product>> result = commanderController.getProductList(request);
        assertEquals(401, result.getCode());
    }
}
