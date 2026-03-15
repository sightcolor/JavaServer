package com.graduation.delivery.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.graduation.delivery.entity.Commander;

import java.util.List;

public interface CommanderService extends IService<Commander> {
    /**
     * 获取待审核的团长申请列表
     */
    List<Commander> getPendingCommanders();

    /**
     * 审核通过团长申请
     */
    void approveCommander(Long id);

    /**
     * 驳回团长申请
     */
    void rejectCommander(Long id);
}
