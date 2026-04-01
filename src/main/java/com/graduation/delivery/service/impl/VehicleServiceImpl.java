package com.graduation.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.delivery.entity.Vehicle;
import com.graduation.delivery.mapper.VehicleMapper;
import com.graduation.delivery.service.VehicleService;
import org.springframework.stereotype.Service;

@Service
public class VehicleServiceImpl extends ServiceImpl<VehicleMapper, Vehicle> implements VehicleService {
    @Override
    public Page<Vehicle> getVehiclePage(Integer page, Integer size, String plateNo, String driverName, Integer status) {
        Page<Vehicle> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Vehicle> wrapper = new LambdaQueryWrapper<>();
        
        if (plateNo != null && !plateNo.isEmpty()) {
            wrapper.like(Vehicle::getPlateNo, plateNo);
        }
        if (driverName != null && !driverName.isEmpty()) {
            wrapper.like(Vehicle::getDriverName, driverName);
        }
        if (status != null) {
            wrapper.eq(Vehicle::getStatus, status);
        }
        
        wrapper.orderByDesc(Vehicle::getCreateTime);
        return this.page(pageParam, wrapper);
    }
}
