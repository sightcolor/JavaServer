package com.graduation.delivery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 路径规划主表实体
 * 对应表: route_plan
 */
@Data
@TableName("route_plan")
public class RoutePlan {
    @TableId(type = IdType.AUTO)
    private Long id;                  // 规划ID
    private String batchNo;           // 调度批次号
    private Long vehicleId;           // 车辆ID
    private BigDecimal totalDemand;   // 总载货量
    private BigDecimal totalDistance; // 预计总里程
    private Integer status;           // 状态
    private Date createTime;          // 规划生成时间
}
