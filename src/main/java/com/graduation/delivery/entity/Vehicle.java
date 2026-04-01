package com.graduation.delivery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 车辆与司机信息表实体
 * 对应表: vehicle
 */
@Data
@TableName("vehicle")
public class Vehicle {
    @TableId(type = IdType.AUTO)
    private Long id;                  // 车辆ID
    private String plateNo;           // 车牌号
    private String vehicleModel;      // 车型
    private String engineNo;          // 发动机号
    private Date buyDate;             // 购买日期
    private String driverName;        // 司机姓名
    private String driverPhone;       // 司机电话
    private BigDecimal maxCapacity;   // 最大载荷容量(kg/体积)
    private Integer status;           // 状态: 0-维修/休息, 1-空闲可用, 2-配送中
    private Date createTime;          // 创建时间
}
