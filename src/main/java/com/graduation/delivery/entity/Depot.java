package com.graduation.delivery.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("depot")
public class Depot {
    @TableId
    private Long id;              // 固定为1
    private String name;          // 配送中心名称
    private String address;       // 详细地址
    private BigDecimal lng;       // 经度
    private BigDecimal lat;       // 纬度
    private Date updateTime;
}
