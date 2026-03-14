package com.graduation.delivery.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.graduation.delivery.controller.dto.RouteAdjustDTO;
import com.graduation.delivery.controller.vo.RoutePlanVO;
import com.graduation.delivery.entity.RoutePlan;
import java.util.List;

public interface RoutePlanService extends IService<RoutePlan> {
    List<RoutePlanVO> getRoutePlansByBatchNo(String batchNo);
    void adjustRoutePlan(RouteAdjustDTO adjustDTO);
}
