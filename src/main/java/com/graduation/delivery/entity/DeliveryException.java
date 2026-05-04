package com.graduation.delivery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

/**
 * 配送异常上报表
 */
@Data
@TableName("delivery_exception")
public class DeliveryException {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long deliveryRecordId; // 关联的配送节点ID
    private Long vehicleId;        // 上报车辆/司机ID
    private Integer exceptionType; // 类型: 1-超时, 2-破损, 3-拒收, 4-车辆故障
    private String description;    // 异常描述
    private Integer handleStatus;  // 处理状态: 0-待处理, 1-已解决
    private Date createTime;       // 上报时间
}
