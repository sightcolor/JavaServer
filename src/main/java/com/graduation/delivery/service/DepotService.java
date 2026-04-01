package com.graduation.delivery.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.graduation.delivery.entity.Depot;

public interface DepotService extends IService<Depot> {
    /**
     * 获取单一配送中心配置
     */
    Depot getDepot();

    /**
     * 更新配送中心配置
     */
    void updateDepot(Depot depot);
}
