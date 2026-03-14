package com.graduation.delivery.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.delivery.entity.Vehicle;
import com.graduation.delivery.mapper.VehicleMapper;
import com.graduation.delivery.service.VehicleService;
import org.springframework.stereotype.Service;

@Service
public class VehicleServiceImpl extends ServiceImpl<VehicleMapper, Vehicle> implements VehicleService {
}
