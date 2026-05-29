package com.graduation.delivery.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.graduation.delivery.common.BusinessException;
import com.graduation.delivery.controller.dto.DispatchTriggerDTO;
import com.graduation.delivery.entity.DeliveryRecord;
import com.graduation.delivery.entity.Depot;
import com.graduation.delivery.entity.Orders;
import com.graduation.delivery.entity.RoutePlan;
import com.graduation.delivery.entity.Vehicle;
import com.graduation.delivery.mapper.OrdersMapper;
import com.graduation.delivery.mapper.VehicleMapper;
import com.graduation.delivery.service.AlgoDispatchService;
import com.graduation.delivery.service.DeliveryRecordService;
import com.graduation.delivery.service.DepotService;
import com.graduation.delivery.service.RoutePlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Service
public class AlgoDispatchServiceImpl implements AlgoDispatchService {

    @Value("${python.algo.url}")
    private String pythonAlgoUrl;

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private VehicleMapper vehicleMapper;

    @Autowired
    private RoutePlanService routePlanService;

    @Autowired
    private DeliveryRecordService deliveryRecordService;

    @Autowired
    private DepotService depotService;
    @Override
    public String dispatch(DispatchTriggerDTO triggerDTO) {
        if (triggerDTO.getOrderIds() == null || triggerDTO.getOrderIds().isEmpty()) {
            throw new BusinessException(400, "调度失败：没有选择任何待调度的订单");
        }
        if (triggerDTO.getVehicleIds() == null || triggerDTO.getVehicleIds().isEmpty()) {
            throw new BusinessException(400, "调度失败：没有选择任何可用的车辆");
        }

        // 1. 查询订单和车辆数据
        List<Orders> ordersList = ordersMapper.selectBatchIds(triggerDTO.getOrderIds());
        List<Vehicle> vehicleList = vehicleMapper.selectBatchIds(triggerDTO.getVehicleIds());

        // 2. 组装请求参数 JSON
        Map<String, Object> requestPayload = new HashMap<>();

        // 构造总仓坐标 (从数据库动态读取配置)
        Depot depotFromDb = depotService.getDepot();
        Map<String, Double> depot = new HashMap<>();
        depot.put("lng", depotFromDb.getLng().doubleValue());
        depot.put("lat", depotFromDb.getLat().doubleValue());
        requestPayload.put("depot", depot);

        // 构造车辆节点
        List<Map<String, Object>> vehicles = new ArrayList<>();
        for (Vehicle v : vehicleList) {
            Map<String, Object> vMap = new HashMap<>();
            vMap.put("id", v.getId());
            vMap.put("capacity", v.getMaxCapacity());
            vehicles.add(vMap);
        }
        requestPayload.put("vehicles", vehicles);

        // 构造需求节点
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        List<Map<String, Object>> nodes = new ArrayList<>();
        Map<Long, Orders> ordersMap = new HashMap<>(); // 用于后续计算需求重量
        for (Orders order : ordersList) {
            ordersMap.put(order.getId(), order);
            
            Map<String, Object> orderMap = new HashMap<>();
            orderMap.put("id", order.getId());
            orderMap.put("lng", order.getLng());
            orderMap.put("lat", order.getLat());
            orderMap.put("demand", order.getDemandWeight());
            orderMap.put("windowStart", sdf.format(order.getWindowStartTime()));
            orderMap.put("windowEnd", sdf.format(order.getWindowEndTime()));
            nodes.add(orderMap);
        }
        requestPayload.put("nodes", nodes);

        // 3. HTTP 调用 Python 微服务
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>(JSON.toJSONString(requestPayload), headers);

        // 生成调度批次号
        String batchNo = "BATCH" + System.currentTimeMillis();
        
        System.out.println("向Python端发送请求：" + pythonAlgoUrl);
        boolean requestSuccess = false;
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(pythonAlgoUrl, request, String.class);
            JSONObject jsonObject = JSON.parseObject(response.getBody());
            System.out.println("Python 返回：" + jsonObject);
            
            if ("success".equals(jsonObject.getString("status"))) {
                JSONArray routes = jsonObject.getJSONArray("routes");
                for (int i = 0; i < routes.size(); i++) {
                    JSONObject routeObj = routes.getJSONObject(i);
                    Long vehicleId = routeObj.getLong("vehicle_id");
                    JSONArray routeSequence = routeObj.getJSONArray("route_sequence");
                    JSONArray arrivalTimes = routeObj.getJSONArray("arrival_times");
                    BigDecimal estimatedDistance = routeObj.getBigDecimal("estimated_distance");
                    
                    // 计算总货物量
                    BigDecimal totalDemand = BigDecimal.ZERO;
                    List<Long> assignedOrderIds = new ArrayList<>();
                    for (int j = 0; j < routeSequence.size(); j++) {
                        Long orderId = routeSequence.getLong(j);
                        assignedOrderIds.add(orderId);
                        Orders order = ordersMap.get(orderId);
                        if (order != null) {
                            totalDemand = totalDemand.add(order.getDemandWeight());
                        }
                    }
                    
                    // 插入 RoutePlan
                    RoutePlan plan = new RoutePlan();
                    plan.setBatchNo(batchNo);
                    plan.setVehicleId(vehicleId);
                    plan.setTotalDemand(totalDemand);
                    plan.setTotalDistance(estimatedDistance);
                    plan.setStatus(0); // 待发车
                    plan.setCreateTime(new Date());
                    routePlanService.save(plan);
                    
                    // 插入 DeliveryRecord
                    long currentTimeMillis = System.currentTimeMillis();
                    for (int j = 0; j < routeSequence.size(); j++) {
                        Long orderId = routeSequence.getLong(j);
                        DeliveryRecord record = new DeliveryRecord();
                        record.setRoutePlanId(plan.getId());
                        record.setOrderId(orderId);
                        record.setVisitSequence(j + 1); // 从1开始
                        
                        // 使用算法端返回的 ETA（相对于当前时间的偏移分钟数）
                        if (arrivalTimes != null && j < arrivalTimes.size()) {
                            record.setEta(new Date(currentTimeMillis + arrivalTimes.getLong(j) * 60000L));
                        } else {
                            throw new BusinessException("算法端未返回预估到达时间，系统拒签收模拟数据");
                        }
                        record.setStatus(0); // 待配送
                        record.setCreateTime(new Date());
                        deliveryRecordService.save(record);
                        
                        // 更新订单状态
                        Orders order = new Orders();
                        order.setId(orderId);
                        order.setStatus(1); // 已规划
                        ordersMapper.updateById(order);
                    }
                    
                    // 更新车辆状态
                    Vehicle vehicle = new Vehicle();
                    vehicle.setId(vehicleId);
                    vehicle.setStatus(2); // 配送中
                    vehicleMapper.updateById(vehicle);
                }
                requestSuccess = true;
                System.out.println("成功生成调度批次号：" + batchNo);
            } else {
                throw new BusinessException("算法处理失败：" + jsonObject.getString("message"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new BusinessException("算法服务调用异常：" + e.getMessage());
        }

        if (!requestSuccess) {
            throw new BusinessException("算法服务未能成功返回调度路线");
        }

        return batchNo;
    }
}
