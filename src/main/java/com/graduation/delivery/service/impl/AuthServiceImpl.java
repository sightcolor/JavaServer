package com.graduation.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.graduation.delivery.common.JwtUtils;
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
            if (admin != null && admin.getPassword().equals(password)) {
                userId = admin.getId();
                realName = admin.getRealName();
            }
        } else if ("COMMANDER".equalsIgnoreCase(role)) {
            LambdaQueryWrapper<Commander> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Commander::getUsername, username);
            Commander commander = commanderService.getOne(wrapper);
            if (commander != null && commander.getPassword().equals(password) && commander.getStatus() == 1) {
                userId = commander.getId();
                realName = commander.getRealName();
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

        return null;
    }

    @Override
    public void register(RegisterDTO registerDTO) {
        // 默认只允许注册团长
        Commander commander = new Commander();
        commander.setUsername(registerDTO.getUsername());
        commander.setPassword(registerDTO.getPassword());
        commander.setRealName(registerDTO.getRealName());
        commander.setPhone(registerDTO.getPhone());
        commander.setCommunityName(registerDTO.getCommunityName());
        commander.setAddress(registerDTO.getAddress());
        commander.setLongitude(registerDTO.getLongitude());
        commander.setLatitude(registerDTO.getLatitude());
        commander.setStatus(1); // 默认启用
        commander.setCreateTime(new Date());

        commanderService.save(commander);
    }
}
