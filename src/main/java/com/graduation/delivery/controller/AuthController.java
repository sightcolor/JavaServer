package com.graduation.delivery.controller;

import com.graduation.delivery.common.Result;
import com.graduation.delivery.controller.dto.LoginDTO;
import com.graduation.delivery.controller.dto.RegisterDTO;
import com.graduation.delivery.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * 1.1 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginDTO loginDTO) {
        Map<String, Object> data = authService.login(loginDTO);
        if (data != null) {
            return Result.success(data);
        } else {
            return Result.error(401, "用户名或密码错误");
        }
    }

    /**
     * 1.2 用户注册 (团长)
     */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody RegisterDTO registerDTO) {
        try {
            authService.register(registerDTO);
            return Result.success();
        } catch (Exception e) {
            return Result.error(400, "注册失败: " + e.getMessage());
        }
    }
}
