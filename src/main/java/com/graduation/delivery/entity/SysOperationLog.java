package com.graduation.delivery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

/**
 * 系统操作审计日志表
 */
@Data
@TableName("sys_operation_log")
public class SysOperationLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String operator;   // 操作人账号(管理员/团长)
    private String module;     // 操作模块(如:调度中心, 订单管理)
    private String action;     // 操作动作(如:触发智能调度, 修改路线)
    private String ipAddress;  // 操作人IP
    private Integer costTime;  // 接口耗时(ms)
    private Date createTime;   // 操作时间
}
