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
    public Page<Vehicle> getAvailableVehiclePage(Integer page, Integer size) {
        Page<Vehicle> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Vehicle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Vehicle::getStatus, 1);
        return this.page(pageParam, wrapper);
    }
}
