package com.graduation.delivery.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.delivery.common.Result;
import com.graduation.delivery.entity.DeliveryException;
import com.graduation.delivery.service.DeliveryExceptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Date;

@RestController
@RequestMapping("/api/delivery-exception")
public class DeliveryExceptionController {

    @Autowired
    private DeliveryExceptionService exceptionService;

    @GetMapping("/page")
    public Result<Page<DeliveryException>> getPage(@RequestParam(defaultValue = "1") Integer page,
                                                   @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(exceptionService.page(new Page<>(page, size)));
    }

    @PostMapping
    public Result<Void> report(@RequestBody DeliveryException exception) {
        exception.setCreateTime(new Date());
        exception.setHandleStatus(0); // 默认待处理
        exceptionService.save(exception);
        return Result.success();
    }
    
    @PutMapping("/handle/{id}")
    public Result<Void> handleException(@PathVariable Long id) {
        DeliveryException exception = new DeliveryException();
        exception.setId(id);
        exception.setHandleStatus(1); // 标记为已解决
        exceptionService.updateById(exception);
        return Result.success();
    }
}
