package com.graduation.delivery.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.delivery.common.BusinessException;
import com.graduation.delivery.common.PasswordUtils;
import com.graduation.delivery.entity.SysAdmin;
import com.graduation.delivery.mapper.SysAdminMapper;
import com.graduation.delivery.service.SysAdminService;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class SysAdminServiceImpl extends ServiceImpl<SysAdminMapper, SysAdmin> implements SysAdminService {

    @Override
    public void addAdmin(Long currentAdminId, SysAdmin newAdmin) {
        // 只有 ID < 10 的管理员可以新增管理员
        if (currentAdminId >= 10) {
            throw new BusinessException("权限不足：只有超级管理员（ID < 10）可以新增管理员账号");
        }

        // 检查用户名是否已存在
        if (this.query().eq("username", newAdmin.getUsername()).count() > 0) {
            throw new BusinessException("该管理员用户名已存在");
        }

        // 密码加密
        newAdmin.setPassword(PasswordUtils.encrypt(newAdmin.getPassword()));
        newAdmin.setCreateTime(new Date());
        this.save(newAdmin);
    }
}
