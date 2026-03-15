package com.graduation.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.delivery.entity.Commander;
import com.graduation.delivery.mapper.CommanderMapper;
import com.graduation.delivery.service.CommanderService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommanderServiceImpl extends ServiceImpl<CommanderMapper, Commander> implements CommanderService {

    @Override
    public List<Commander> getPendingCommanders() {
        LambdaQueryWrapper<Commander> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Commander::getStatus, 0);
        wrapper.orderByDesc(Commander::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    public void approveCommander(Long id) {
        Commander commander = new Commander();
        commander.setId(id);
        commander.setStatus(1); // 设置为正常
        this.updateById(commander);
    }

    @Override
    public void rejectCommander(Long id) {
        // 直接物理删除待审核记录
        this.removeById(id);
    }
}
