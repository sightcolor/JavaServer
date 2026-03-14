package com.graduation.delivery.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.delivery.entity.SysAdmin;
import com.graduation.delivery.mapper.SysAdminMapper;
import com.graduation.delivery.service.SysAdminService;
import org.springframework.stereotype.Service;

@Service
public class SysAdminServiceImpl extends ServiceImpl<SysAdminMapper, SysAdmin> implements SysAdminService {
}
