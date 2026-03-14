package com.graduation.delivery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单聚合表实体
 * 对应表: orders
 */
@Data
@TableName("orders")
public class Orders {
    @TableId(type = IdType.AUTO)
    private Long id;                 // 订单ID
    private String orderNo;          // 业务订单号
    private Long commanderId;        // 所属团长ID
    private BigDecimal demandWeight; // 货物需求量
    private BigDecimal lng;          // 配送经度
    private BigDecimal lat;          // 配送纬度
    private Date windowStartTime;    // 早到达时间窗
    private Date windowEndTime;      // 晚到达时间窗
    private Integer status;          // 状态 (0-待规划, 1-已规划, 2-配送中, 3-已完成, 4-异常)
    private String remark;           // 团长备注
    private Date createTime;         // 下单时间
    private Date updateTime;         // 更新时间
}
