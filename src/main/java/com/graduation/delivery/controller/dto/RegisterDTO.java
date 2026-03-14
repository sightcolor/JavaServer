package com.graduation.delivery.controller.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class RegisterDTO {
    private String username;
    private String password;
    private String realName;
    private String phone;
    private String communityName;
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
}
