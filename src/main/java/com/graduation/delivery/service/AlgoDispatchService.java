package com.graduation.delivery.service;

import com.graduation.delivery.controller.dto.DispatchTriggerDTO;

public interface AlgoDispatchService {
    /**
     * 调用Python微服务进行DRL智能调度
     * @param triggerDTO 派单参数（订单和车辆信息）
     * @return 批次号
     */
    String dispatch(DispatchTriggerDTO triggerDTO);
}
