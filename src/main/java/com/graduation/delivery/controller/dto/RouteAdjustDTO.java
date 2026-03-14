package com.graduation.delivery.controller.dto;

import lombok.Data;
import java.util.List;

/**
 * 路线人工微调DTO
 */
@Data
public class RouteAdjustDTO {
    private Long routePlanId;
    private List<NodeAdjust> adjustedNodes;

    @Data
    public static class NodeAdjust {
        private Long recordId;
        private Integer newSequence;
    }
}
