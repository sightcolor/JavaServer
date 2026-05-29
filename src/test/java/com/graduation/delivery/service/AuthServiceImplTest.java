package com.graduation.delivery.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.graduation.delivery.common.BusinessException;
import com.graduation.delivery.common.JwtUtils;
import com.graduation.delivery.common.PasswordUtils;
import com.graduation.delivery.controller.dto.LoginDTO;
import com.graduation.delivery.controller.dto.RegisterDTO;
import com.graduation.delivery.entity.Commander;
import com.graduation.delivery.entity.SysAdmin;
import com.graduation.delivery.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceImplTest {

    @Mock
    private CommanderService commanderService;

    @Mock
    private SysAdminService sysAdminService;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    public void testLoginAdminSuccess() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("admin");
        loginDTO.setPassword("123456");
        loginDTO.setRole("ADMIN");

        SysAdmin mockAdmin = new SysAdmin();
        mockAdmin.setId(1L);
        mockAdmin.setUsername("admin");
        mockAdmin.setPassword(PasswordUtils.encrypt("123456"));
        mockAdmin.setRealName("超级管理员");

        when(sysAdminService.getOne(any(LambdaQueryWrapper.class))).thenReturn(mockAdmin);

        Map<String, Object> result = authService.login(loginDTO);
        
        assertNotNull(result);
        assertEquals(1L, result.get("userId"));
        assertEquals("admin", result.get("username"));
        assertEquals("ADMIN", result.get("role"));
        assertNotNull(result.get("token"));
    }

    @Test
    public void testLoginCommanderSuccess() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("commander1");
        loginDTO.setPassword("123456");
        loginDTO.setRole("COMMANDER");

        Commander mockCommander = new Commander();
        mockCommander.setId(10L);
        mockCommander.setUsername("commander1");
        mockCommander.setPassword(PasswordUtils.encrypt("123456"));
        mockCommander.setRealName("张团长");
        mockCommander.setStatus(1); // 审核通过

        when(commanderService.getOne(any(LambdaQueryWrapper.class))).thenReturn(mockCommander);

        Map<String, Object> result = authService.login(loginDTO);

        assertNotNull(result);
        assertEquals(10L, result.get("userId"));
        assertEquals("commander1", result.get("username"));
        assertEquals("COMMANDER", result.get("role"));
        assertNotNull(result.get("token"));
    }

    @Test
    public void testLoginCommanderPending() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("commander_pending");
        loginDTO.setPassword("123456");
        loginDTO.setRole("COMMANDER");

        Commander mockCommander = new Commander();
        mockCommander.setId(11L);
        mockCommander.setUsername("commander_pending");
        mockCommander.setPassword(PasswordUtils.encrypt("123456"));
        mockCommander.setStatus(0); // 待审核

        when(commanderService.getOne(any(LambdaQueryWrapper.class))).thenReturn(mockCommander);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.login(loginDTO);
        });

        assertTrue(exception.getMessage().contains("审核中"));
    }

    @Test
    public void testLoginFailedWrongPassword() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("admin");
        loginDTO.setPassword("wrong_password");
        loginDTO.setRole("ADMIN");

        SysAdmin mockAdmin = new SysAdmin();
        mockAdmin.setId(1L);
        mockAdmin.setUsername("admin");
        mockAdmin.setPassword(PasswordUtils.encrypt("123456"));

        when(sysAdminService.getOne(any(LambdaQueryWrapper.class))).thenReturn(mockAdmin);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.login(loginDTO);
        });

        assertEquals("用户名或密码错误", exception.getMessage());
    }

    @Test
    public void testRegisterSuccess() {
        RegisterDTO dto = new RegisterDTO();
        dto.setUsername("new_commander");
        dto.setPassword("123456");
        dto.setRealName("李团长");

        when(commanderService.count(any(LambdaQueryWrapper.class))).thenReturn(0L);

        authService.register(dto);

        verify(commanderService, times(1)).save(any(Commander.class));
    }

    @Test
    public void testRegisterDuplicateUsername() {
        RegisterDTO dto = new RegisterDTO();
        dto.setUsername("existing_user");

        when(commanderService.count(any(LambdaQueryWrapper.class))).thenReturn(1L);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.register(dto);
        });

        assertTrue(exception.getMessage().contains("已存在"));
        verify(commanderService, never()).save(any(Commander.class));
    }
}
