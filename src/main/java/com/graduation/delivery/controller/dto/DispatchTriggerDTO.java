package com.graduation.delivery.controller.dto;

import lombok.Data;
import java.util.List;

/**
 * AI调度触发参数
 */
@Data
public class DispatchTriggerDTO {
    private List<Long> orderIds;
    private List<Long> vehicleIds;
}
