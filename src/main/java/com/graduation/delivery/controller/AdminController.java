package com.graduation.delivery.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.delivery.common.JwtUtils;
import com.graduation.delivery.common.Result;
import com.graduation.delivery.controller.dto.DispatchTriggerDTO;
import com.graduation.delivery.controller.dto.RouteAdjustDTO;
import com.graduation.delivery.controller.vo.OrderPoolVO;
import com.graduation.delivery.controller.vo.RoutePlanVO;
import com.graduation.delivery.entity.Commander;
import com.graduation.delivery.entity.Depot;
import com.graduation.delivery.entity.Orders;
import com.graduation.delivery.entity.SysAdmin;
import com.graduation.delivery.entity.Vehicle;
import com.graduation.delivery.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;

import java.util.Date;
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
    @Autowired
    private DepotService depotService;

    /**
     * 3.1 车辆资源分页查询 (支持条件过滤)
     */
    @GetMapping("/vehicle/page")
    public Result<Page<Vehicle>> getVehiclePage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String plateNo,
            @RequestParam(required = false) String driverName,
            @RequestParam(required = false) Integer status) {
        return Result.success(vehicleService.getVehiclePage(page, size, plateNo, driverName, status));
    }

    /**
     * 新增接口：查询配送中心信息 (配送起点)
     */
    @GetMapping("/depot")
    public Result<Depot> getDepot() {
        return Result.success(depotService.getDepot());
    }

    /**
     * 新增接口：更新配送中心 (支持在地图选择后提交坐标和地址)
     */
    @PostMapping("/depot")
    public Result<Void> updateDepot(@RequestBody Depot depot) {
        depotService.updateDepot(depot);
        return Result.success();
    }

    /**
     * 3.2 车辆资源 - 新增
     */
    @PostMapping("/vehicle")
    public Result<Void> addVehicle(@RequestBody Vehicle vehicle) {
        vehicle.setCreateTime(new Date());
        vehicleService.save(vehicle);
        return Result.success();
    }

    /**
     * 3.2 车辆资源 - 修改
     */
    @PutMapping("/vehicle")
    public Result<Void> updateVehicle(@RequestBody Vehicle vehicle) {
        vehicleService.updateById(vehicle);
        return Result.success();
    }

    /**
     * 3.2 车辆资源 - 删除
     */
    @DeleteMapping("/vehicle/{id}")
    public Result<Void> deleteVehicle(@PathVariable Long id) {
        vehicleService.removeById(id);
        return Result.success();
    }

    /**
     * 3.2 车辆资源 - 详情查询
     */
    @GetMapping("/vehicle/{id}")
    public Result<Vehicle> getVehicleDetail(@PathVariable Long id) {
        return Result.success(vehicleService.getById(id));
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
     * 管理员查询全部历史订单列表
     */
    @GetMapping("/order/page")
    public Result<Page<Orders>> getOrderPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String orderNo) {
        return Result.success(ordersService.getOrderPageForAdmin(page, size, status, orderNo));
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
    public Result<Void> approveCommander(@PathVariable Long id, HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String role = JwtUtils.getRole(token);
        if (role == null) {
            return Result.error(401, "登录已过期，请重新登录");
        }
        if (!"ADMIN".equalsIgnoreCase(role)) {
            return Result.error(403, "权限不足，仅管理员可审核");
        }
        
        commanderService.approveCommander(id);
        return Result.success();
    }

    /**
     * 3.6 驳回团长申请
     */
    @PostMapping("/commander/reject/{id}")
    public Result<Void> rejectCommander(@PathVariable Long id, HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String role = JwtUtils.getRole(token);
        if (!"ADMIN".equalsIgnoreCase(role)) {
            return Result.error(403, "权限不足，仅管理员可审核");
        }
        
        commanderService.rejectCommander(id);
        return Result.success();
    }

    /**
     * 3.4 新增管理员 (限 ID < 10 的管理员操作)
     */
    @PostMapping("/sys-admin")
    public Result<Void> addAdmin(@RequestBody SysAdmin newAdmin, HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long currentAdminId = JwtUtils.getUserId(token);
        if (currentAdminId == null) {
            return Result.error(401, "请登录后操作");
        }
        
        sysAdminService.addAdmin(currentAdminId, newAdmin);
        return Result.success();
    }

    /**
     * 4.1 触发深度强化学习调度 (一键派单)
     */
    @PostMapping("/dispatch/trigger-ai")
    public Result<Map<String, String>> triggerAiDispatch(@RequestBody DispatchTriggerDTO dto, HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String role = JwtUtils.getRole(token);
        if (role == null) {
            return Result.error(401, "登录已过期，请重新登录");
        }
        if (!"ADMIN".equalsIgnoreCase(role)) {
            return Result.error(403, "权限不足，仅管理员可触发调度");
        }
        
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
