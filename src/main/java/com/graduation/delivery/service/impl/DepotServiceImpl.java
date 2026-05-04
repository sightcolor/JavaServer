package com.graduation.delivery.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.delivery.entity.Depot;
import com.graduation.delivery.mapper.DepotMapper;
import com.graduation.delivery.service.DepotService;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class DepotServiceImpl extends ServiceImpl<DepotMapper, Depot> implements DepotService {

    private static final Long DEPOT_ID = 1L;

    @Override
    public Depot getDepot() {
        Depot depot = getById(DEPOT_ID);
        if (depot == null) {
            throw new com.graduation.delivery.common.BusinessException("配送中心未设置，请先在前端设置");
        }
        return depot;
    }

    @Override
    public void updateDepot(Depot depot) {
        depot.setId(DEPOT_ID);
        depot.setUpdateTime(new Date());
        // 如果不存在则插入
        if (getById(DEPOT_ID) == null) {
            save(depot);
        } else {
            updateById(depot);
        }
    }
}
