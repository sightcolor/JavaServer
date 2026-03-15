package com.graduation.delivery.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.delivery.common.Result;
import com.graduation.delivery.controller.dto.DispatchTriggerDTO;
import com.graduation.delivery.controller.dto.RouteAdjustDTO;
import com.graduation.delivery.controller.vo.OrderPoolVO;
import com.graduation.delivery.controller.vo.RoutePlanVO;
import com.graduation.delivery.entity.Commander;
import com.graduation.delivery.entity.SysAdmin;
import com.graduation.delivery.entity.Vehicle;
import com.graduation.delivery.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 模块三与模块四：平台管理端业务 (Admin)
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private VehicleService vehicleService;
    @Autowired
    private OrdersService ordersService;
    @Autowired
    private AlgoDispatchService algoDispatchService;
    @Autowired
    private RoutePlanService routePlanService;
    @Autowired
    private CommanderService commanderService;
    @Autowired
    private SysAdminService sysAdminService;

    /**
     * 3.1 车辆资源分页查询
     */
    @GetMapping("/vehicle/page")
    public Result<Page<Vehicle>> getVehiclePage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(vehicleService.getAvailableVehiclePage(page, size));
    }

    /**
     * 3.2 订单池聚合查询
     */
    @GetMapping("/order/pool")
    public Result<List<OrderPoolVO>> getOrderPool() {
        // 调用Service查询并拼接返回结果
        List<OrderPoolVO> poolList = ordersService.getPendingOrderPool();
        return Result.success(poolList);
    }

    /**
     * 3.3 查询待审核的团长申请列表
     */
    @GetMapping("/commander/pending")
    public Result<List<Commander>> getPendingCommanders() {
        return Result.success(commanderService.getPendingCommanders());
    }

    /**
     * 3.3 审核通过团长申请
     */
    @PostMapping("/commander/approve/{id}")
    public Result<Void> approveCommander(@PathVariable Long id) {
        commanderService.approveCommander(id);
        return Result.success();
    }

    /**
     * 3.6 驳回团长申请
     */
    @PostMapping("/commander/reject/{id}")
    public Result<Void> rejectCommander(@PathVariable Long id) {
        commanderService.rejectCommander(id);
        return Result.success();
    }

    /**
     * 3.4 新增管理员 (限 ID < 10 的管理员操作)
     */
    @PostMapping("/sys-admin")
    public Result<Void> addAdmin(@RequestBody SysAdmin newAdmin) {
        // 模拟从Token获取当前管理员ID
        Long currentAdminId = 1L; 
        sysAdminService.addAdmin(currentAdminId, newAdmin);
        return Result.success();
    }

    /**
     * 4.1 触发深度强化学习调度 (一键派单)
     */
    @PostMapping("/dispatch/trigger-ai")
    public Result<Map<String, String>> triggerAiDispatch(@RequestBody DispatchTriggerDTO dto) {
        String batchNo = algoDispatchService.dispatch(dto);

        Map<String, String> data = new HashMap<>();
        data.put("batchNo", batchNo);
        data.put("message", "算法调度成功，共生成路线记录");
        
        return Result.success(data);
    }

    /**
     * 4.2 调度批次路线结果查询 (用于地图可视化)
     */
    @GetMapping("/dispatch/plan/{batchNo}")
    public Result<List<RoutePlanVO>> getRoutePlanByBatch(@PathVariable("batchNo") String batchNo) {
        List<RoutePlanVO> result = routePlanService.getRoutePlansByBatchNo(batchNo);
        return Result.success(result);
    }

    /**
     * 4.3 路线人工微调 (手动拖拽更新顺序)
     */
    @PutMapping("/dispatch/plan/adjust")
    public Result<Void> adjustRoutePlan(@RequestBody RouteAdjustDTO dto) {
        routePlanService.adjustRoutePlan(dto);
        return Result.success();
    }
}
