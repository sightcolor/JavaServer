package com.graduation.delivery.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.delivery.entity.Vehicle;

public interface VehicleService extends IService<Vehicle> {
    /**
     * 分页查询可用车辆 (支持条件过滤)
     */
    Page<Vehicle> getVehiclePage(Integer page, Integer size, String plateNo, String driverName, Integer status);
}
