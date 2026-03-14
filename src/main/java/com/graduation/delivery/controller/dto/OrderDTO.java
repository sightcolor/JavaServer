package com.graduation.delivery.controller.dto;

import lombok.Data;
import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;

/**
 * 团长上报订单传输层对象
 */
@Data
public class OrderDTO {
    private BigDecimal demandWeight; // 需求重量和体积
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date windowStartTime;    // 最早到达时间
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date windowEndTime;      // 最晚到达时间
    
    private String remark;           // 备注
}
