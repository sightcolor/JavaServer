package com.graduation.delivery.entity;

import org.junit.jupiter.api.Test;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;

public class DeliveryExceptionTest {

    @Test
    public void testGettersAndSetters() {
        DeliveryException exception = new DeliveryException();
        exception.setId(1L);
        exception.setDeliveryRecordId(100L);
        exception.setVehicleId(200L);
        exception.setExceptionType(1);
        exception.setDescription("Timeout");
        exception.setHandleStatus(0);
        Date now = new Date();
        exception.setCreateTime(now);

        assertEquals(1L, exception.getId());
        assertEquals(100L, exception.getDeliveryRecordId());
        assertEquals(200L, exception.getVehicleId());
        assertEquals(1, exception.getExceptionType());
        assertEquals("Timeout", exception.getDescription());
        assertEquals(0, exception.getHandleStatus());
        assertEquals(now, exception.getCreateTime());
    }
}
