package com.graduation.delivery.controller.dto;

import lombok.Data;
import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;
import java.util.List;

/**
 * 团长带批量商品明细上报订单传输层对象
 */
@Data
public class OrderSubmitDTO {
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date windowStartTime;    // 最早到达时间
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date windowEndTime;      // 最晚到达时间
    
    private String remark;           // 备注
    
    private BigDecimal longitude;    // 自定义配送位置经度(可选)
    
    private BigDecimal latitude;     // 自定义配送位置纬度(可选)
    
    private List<OrderItemDTO> items; // 商品明细列表
}
