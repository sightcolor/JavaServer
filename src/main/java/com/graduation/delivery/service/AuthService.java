package com.graduation.delivery.service;

import com.graduation.delivery.controller.dto.LoginDTO;
import com.graduation.delivery.controller.dto.RegisterDTO;
import java.util.Map;

public interface AuthService {
    Map<String, Object> login(LoginDTO loginDTO);
    void register(RegisterDTO registerDTO);
}
