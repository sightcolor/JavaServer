package com.graduation.delivery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 团长信息表实体
 * 对应表: commander
 */
@Data
@TableName("commander")
public class Commander {
    @TableId(type = IdType.AUTO)
    private Long id;                 // 团长ID
    private String username;         // 登录账号
    private String password;         // 登录密码
    private String realName;         // 团长姓名
    private String phone;            // 联系电话
    private String communityName;    // 负责小区/提货点名称
    private String address;          // 详细地址
    private BigDecimal longitude;    // 经度
    private BigDecimal latitude;     // 纬度
    private Integer status;          // 状态: 0-禁用, 1-正常
    private Date createTime;         // 创建时间
}
