package com.graduation.delivery.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.delivery.common.Result;
import com.graduation.delivery.entity.DeliveryException;
import com.graduation.delivery.service.DeliveryExceptionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
public class DeliveryExceptionControllerTest {

    @Mock
    private DeliveryExceptionService exceptionService;

    @InjectMocks
    private DeliveryExceptionController exceptionController;

    @Test
    public void testReport() {
        Mockito.when(exceptionService.save(any(DeliveryException.class))).thenReturn(true);
        Result<Void> result = exceptionController.report(new DeliveryException());
        assertEquals(200, result.getCode());
    }

    @Test
    public void testGetPage() {
        Page<DeliveryException> page = new Page<>();
        page.setRecords(Arrays.asList(new DeliveryException()));
        Mockito.when(exceptionService.page(any(Page.class))).thenReturn(page);

        Result<Page<DeliveryException>> result = exceptionController.getPage(1, 10);
        assertEquals(200, result.getCode());
        assertEquals(1, result.getData().getRecords().size());
    }

    @Test
    public void testHandle() {
        Mockito.when(exceptionService.updateById(any(DeliveryException.class))).thenReturn(true);
        Result<Void> result = exceptionController.handleException(1L);
        assertEquals(200, result.getCode());
    }
}
