package com.graduation.delivery.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.delivery.entity.DeliveryException;
import com.graduation.delivery.mapper.DeliveryExceptionMapper;
import com.graduation.delivery.service.DeliveryExceptionService;
import org.springframework.stereotype.Service;

@Service
public class DeliveryExceptionServiceImpl extends ServiceImpl<DeliveryExceptionMapper, DeliveryException> implements DeliveryExceptionService {
}
