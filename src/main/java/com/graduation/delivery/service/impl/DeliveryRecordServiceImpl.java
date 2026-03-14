package com.graduation.delivery.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.delivery.entity.DeliveryRecord;
import com.graduation.delivery.mapper.DeliveryRecordMapper;
import com.graduation.delivery.service.DeliveryRecordService;
import org.springframework.stereotype.Service;

@Service
public class DeliveryRecordServiceImpl extends ServiceImpl<DeliveryRecordMapper, DeliveryRecord> implements DeliveryRecordService {
}
