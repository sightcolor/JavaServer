package com.graduation.delivery.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.delivery.common.Result;
import com.graduation.delivery.entity.SysOperationLog;
import com.graduation.delivery.service.SysOperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/log")
public class SysOperationLogController {

    @Autowired
    private SysOperationLogService logService;

    @GetMapping("/page")
    public Result<Page<SysOperationLog>> getPage(@RequestParam(defaultValue = "1") Integer page,
                                                 @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(logService.page(new Page<>(page, size)));
    }
}
