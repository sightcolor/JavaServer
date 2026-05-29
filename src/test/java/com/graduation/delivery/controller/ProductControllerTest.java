package com.graduation.delivery.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.delivery.common.Result;
import com.graduation.delivery.entity.Product;
import com.graduation.delivery.service.ProductService;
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
public class ProductControllerTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    @Test
    public void testGetPage() {
        Page<Product> page = new Page<>();
        page.setRecords(Arrays.asList(new Product()));
        Mockito.when(productService.page(any(Page.class))).thenReturn(page);

        Result<Page<Product>> result = productController.getPage(1, 10);
        assertEquals(200, result.getCode());
        assertEquals(1, result.getData().getRecords().size());
    }

    @Test
    public void testAdd() {
        Mockito.when(productService.save(any(Product.class))).thenReturn(true);
        Result<Void> result = productController.add(new Product());
        assertEquals(200, result.getCode());
    }

    @Test
    public void testUpdate() {
        Mockito.when(productService.updateById(any(Product.class))).thenReturn(true);
        Result<Void> result = productController.update(new Product());
        assertEquals(200, result.getCode());
    }

    @Test
    public void testDelete() {
        Mockito.when(productService.removeById(any(Long.class))).thenReturn(true);
        Result<Void> result = productController.delete(1L);
        assertEquals(200, result.getCode());
    }
}
