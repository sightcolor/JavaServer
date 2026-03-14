package com.graduation.delivery.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.delivery.entity.Commander;
import com.graduation.delivery.mapper.CommanderMapper;
import com.graduation.delivery.service.CommanderService;
import org.springframework.stereotype.Service;

@Service
public class CommanderServiceImpl extends ServiceImpl<CommanderMapper, Commander> implements CommanderService {
}
