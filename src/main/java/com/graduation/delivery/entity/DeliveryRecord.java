package com.graduation.delivery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

/**
 * 配送记录节点实体
 * 对应表: delivery_record
 */
@Data
@TableName("delivery_record")
public class DeliveryRecord {
    @TableId(type = IdType.AUTO)
    private Long id;                  // 记录ID
    private Long routePlanId;         // 关联路程规划ID
    private Long orderId;             // 关联订单ID
    private Integer visitSequence;    // 访问顺序
    private Date eta;                  // 预计到达时间
    private Date actualArriveTime;    // 实际到达时间
    private Integer status;           // 节点状态: 0-待配送, 1-已送达, 2-超时送达
    private Date createTime;          // 记录生成时间
}
