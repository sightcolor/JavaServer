package com.graduation.delivery.controller;

import com.graduation.delivery.common.Result;
import com.graduation.delivery.controller.dto.LoginDTO;
import com.graduation.delivery.controller.dto.RegisterDTO;
import com.graduation.delivery.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Test
    public void testLogin() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("admin");
        loginDTO.setPassword("123456");
        loginDTO.setRole("ADMIN");

        Map<String, Object> mockResult = new HashMap<>();
        mockResult.put("token", "mock_token");
        mockResult.put("role", "ADMIN");

        Mockito.when(authService.login(any(LoginDTO.class))).thenReturn(mockResult);

        Result<Map<String, Object>> result = authController.login(loginDTO);
        
        assertEquals(200, result.getCode());
        assertNotNull(result.getData());
        assertEquals("mock_token", result.getData().get("token"));
    }

    @Test
    public void testRegister() {
        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setUsername("newuser");
        registerDTO.setPassword("123456");

        Mockito.doNothing().when(authService).register(any(RegisterDTO.class));

        Result<Void> result = authController.register(registerDTO);
        
        assertEquals(200, result.getCode());
    }
}
