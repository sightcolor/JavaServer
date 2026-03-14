package com.graduation.delivery.controller.dto;

import lombok.Data;

/**
 * 登录请求的DTO
 */
@Data
public class LoginDTO {
    private String username;
    private String password;
    private String role; // ADMIN or COMMANDER
}
