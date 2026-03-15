package com.graduation.delivery.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.graduation.delivery.entity.SysAdmin;

public interface SysAdminService extends IService<SysAdmin> {
    /**
     * 新增管理员 (由于限制 id < 10 的才有权限)
     * @param currentAdminId 当前操作人的ID
     * @param newAdmin 新增的管理员信息
     */
    void addAdmin(Long currentAdminId, SysAdmin newAdmin);
}
