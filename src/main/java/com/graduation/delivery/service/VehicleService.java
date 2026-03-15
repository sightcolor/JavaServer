package com.graduation.delivery.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.delivery.entity.Vehicle;

public interface VehicleService extends IService<Vehicle> {
    Page<Vehicle> getAvailableVehiclePage(Integer page, Integer size);
}
