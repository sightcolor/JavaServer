package com.graduation.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.graduation.delivery.common.BusinessException;
import com.graduation.delivery.common.JwtUtils;
import com.graduation.delivery.common.PasswordUtils;
import com.graduation.delivery.controller.dto.LoginDTO;
import com.graduation.delivery.controller.dto.RegisterDTO;
import com.graduation.delivery.entity.Commander;
import com.graduation.delivery.entity.SysAdmin;
import com.graduation.delivery.service.AuthService;
import com.graduation.delivery.service.CommanderService;
import com.graduation.delivery.service.SysAdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private CommanderService commanderService;

    @Autowired
    private SysAdminService sysAdminService;

    @Override
    public Map<String, Object> login(LoginDTO loginDTO) {
        String username = loginDTO.getUsername();
        String password = loginDTO.getPassword();
        String role = loginDTO.getRole();

        Long userId = null;
        String realName = null;

        if ("ADMIN".equalsIgnoreCase(role)) {
            LambdaQueryWrapper<SysAdmin> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysAdmin::getUsername, username);
            SysAdmin admin = sysAdminService.getOne(wrapper);
            if (admin != null && (PasswordUtils.matches(password, admin.getPassword()) || password.equals(admin.getPassword()))) {
                userId = admin.getId();
                realName = admin.getRealName();
            }
        } else if ("COMMANDER".equalsIgnoreCase(role)) {
            LambdaQueryWrapper<Commander> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Commander::getUsername, username);
            Commander commander = commanderService.getOne(wrapper);
            // 兼容手动在数据库插入明文密码的情况
            if (commander != null && (PasswordUtils.matches(password, commander.getPassword()) || password.equals(commander.getPassword()))) {
                if (commander.getStatus() == 0) {
                    throw new BusinessException("账号审核中，请联系管理员审核通过后再登录");
                }
                if (commander.getStatus() == 1) {
                    userId = commander.getId();
                    realName = commander.getRealName();
                }
            }
        }

        if (userId != null) {
            String token = JwtUtils.generateToken(userId, username, role.toUpperCase());
            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("userId", userId);
            result.put("username", username);
            result.put("role", role.toUpperCase());
            return result;
        }

        throw new BusinessException(401, "用户名或密码错误");
    }

    @Override
    public void register(RegisterDTO registerDTO) {
        // 1. 检查用户名是否已存在
        LambdaQueryWrapper<Commander> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Commander::getUsername, registerDTO.getUsername());
        long count = commanderService.count(wrapper);
        if (count > 0) {
            throw new BusinessException("用户名已存在，请更换");
        }

        // 2. 默认只允许注册团长
        Commander commander = new Commander();
        commander.setUsername(registerDTO.getUsername());
        // 使用加密后的密码
        commander.setPassword(PasswordUtils.encrypt(registerDTO.getPassword()));
        commander.setRealName(registerDTO.getRealName());
        commander.setPhone(registerDTO.getPhone());
        commander.setCommunityName(registerDTO.getCommunityName());
        commander.setAddress(registerDTO.getAddress());
        commander.setLongitude(registerDTO.getLongitude());
        commander.setLatitude(registerDTO.getLatitude());
        commander.setStatus(0); // 默认为0，待审核
        commander.setCreateTime(new Date());

        commanderService.save(commander);
    }
}
