package com.graduation.delivery.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.graduation.delivery.entity.Commander;
import com.graduation.delivery.mapper.CommanderMapper;
import com.graduation.delivery.service.impl.CommanderServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CommanderServiceImplTest {

    @Mock
    private CommanderMapper commanderMapper;

    @InjectMocks
    private CommanderServiceImpl commanderService;

    @Test
    public void testGetPendingCommanders() {
        CommanderServiceImpl spyService = spy(commanderService);
        Commander commander = new Commander();
        commander.setId(1L);
        doReturn(Arrays.asList(commander)).when(spyService).list(any(LambdaQueryWrapper.class));

        List<Commander> result = spyService.getPendingCommanders();
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
    }

    @Test
    public void testApproveCommander() {
        CommanderServiceImpl spyService = spy(commanderService);
        doReturn(true).when(spyService).updateById(any(Commander.class));

        spyService.approveCommander(1L);
        verify(spyService, times(1)).updateById(any(Commander.class));
    }

    @Test
    public void testRejectCommander() {
        CommanderServiceImpl spyService = spy(commanderService);
        doReturn(true).when(spyService).removeById(any(Long.class));

        spyService.rejectCommander(1L);
        verify(spyService, times(1)).removeById(any(Long.class));
    }
}
