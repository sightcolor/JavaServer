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
            // 系统层面返回默认，但通常由数据库初初始化
            depot = new Depot();
            depot.setId(DEPOT_ID);
            depot.setName("默认配送中心");
            depot.setAddress("未设置地址");
            depot.setLng(java.math.BigDecimal.valueOf(116.3800));
            depot.setLat(java.math.BigDecimal.valueOf(39.9000));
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
