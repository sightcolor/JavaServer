package com.graduation.delivery.controller.vo;

import lombok.Data;
import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;
import java.util.List;

/**
 * 路线规划结果展示类
 */
@Data
public class RoutePlanVO {
    private Long routePlanId;
    private Long vehicleId;
    private String plateNo;
    private BigDecimal totalDistance;
    private List<NodeVO> nodes;

    @Data
    public static class NodeVO {
        private Long recordId;
        private Long orderId;
        private String communityName;
        private String address;
        private BigDecimal lng;
        private BigDecimal lat;
        private Integer visitSequence;
        
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        private Date eta;
    }
}
