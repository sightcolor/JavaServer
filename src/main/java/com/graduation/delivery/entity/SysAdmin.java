package com.graduation.delivery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

/**
 * 系统管理员表实体
 * 对应表: sys_admin
 */
@Data
@TableName("sys_admin")
public class SysAdmin {
    @TableId(type = IdType.AUTO)
    private Long id;            // 管理员ID
    private String username;    // 登录账号
    private String password;    // 登录密码
    private String realName;    // 真实姓名
    private Date createTime;    // 创建时间
    private Date updateTime;    // 更新时间
}
