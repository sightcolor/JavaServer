package com.graduation.delivery.controller.dto;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;

public class OrderSubmitDTOTest {

    @Test
    public void testGettersAndSetters() {
        OrderSubmitDTO dto = new OrderSubmitDTO();
        Date startTime = new Date();
        Date endTime = new Date(startTime.getTime() + 3600000);
        
        dto.setWindowStartTime(startTime);
        dto.setWindowEndTime(endTime);
        dto.setRemark("Handle with care");
        dto.setLongitude(new BigDecimal("116.397128"));
        dto.setLatitude(new BigDecimal("39.916527"));
        dto.setItems(new ArrayList<>());

        assertEquals(startTime, dto.getWindowStartTime());
        assertEquals(endTime, dto.getWindowEndTime());
        assertEquals("Handle with care", dto.getRemark());
        assertEquals(new BigDecimal("116.397128"), dto.getLongitude());
        assertEquals(new BigDecimal("39.916527"), dto.getLatitude());
        assertNotNull(dto.getItems());
    }
}
