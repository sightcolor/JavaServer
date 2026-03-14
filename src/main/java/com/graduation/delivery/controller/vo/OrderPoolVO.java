package com.graduation.delivery.controller.vo;

import lombok.Data;
import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;

/**
 * 调度池订单VO展示类
 */
@Data
public class OrderPoolVO {
    private Long orderId;
    private String commanderName;
    private String communityName;
    private BigDecimal demandWeight;
    private BigDecimal lng;
    private BigDecimal lat;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date windowStartTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date windowEndTime;
}
