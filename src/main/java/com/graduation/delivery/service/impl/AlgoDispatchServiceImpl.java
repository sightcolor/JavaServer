package com.graduation.delivery.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.graduation.delivery.controller.dto.DispatchTriggerDTO;
import com.graduation.delivery.entity.Orders;
import com.graduation.delivery.entity.Vehicle;
import com.graduation.delivery.mapper.OrdersMapper;
import com.graduation.delivery.mapper.VehicleMapper;
import com.graduation.delivery.service.AlgoDispatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AlgoDispatchServiceImpl implements AlgoDispatchService {

    @Value("${python.algo.url}")
    private String pythonAlgoUrl;

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private VehicleMapper vehicleMapper;

    @Override
    public String dispatch(DispatchTriggerDTO triggerDTO) {
        // 1. 查询订单和车辆数据
        List<Orders> ordersList = ordersMapper.selectBatchIds(triggerDTO.getOrderIds());
        List<Vehicle> vehicleList = vehicleMapper.selectBatchIds(triggerDTO.getVehicleIds());

        // 2. 组装请求参数 JSON
        Map<String, Object> requestPayload = new HashMap<>();

        // 构造总仓坐标(预设或读取配置)
        Map<String, Double> depot = new HashMap<>();
        depot.put("lng", 116.3800);
        depot.put("lat", 39.9000);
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
        List<Map<String, Object>> nodes = new ArrayList<>();
        for (Orders order : ordersList) {
            Map<String, Object> orderMap = new HashMap<>();
            orderMap.put("id", order.getId());
            orderMap.put("lng", order.getLng());
            orderMap.put("lat", order.getLat());
            orderMap.put("demand", order.getDemandWeight());
            orderMap.put("windowStart", order.getWindowStartTime());
            orderMap.put("windowEnd", order.getWindowEndTime());
            nodes.add(orderMap);
        }
        requestPayload.put("nodes", nodes);

        // 3. HTTP 调用 Python 微服务
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>(JSON.toJSONString(requestPayload), headers);

        System.out.println("向Python端发送请求：" + pythonAlgoUrl);
        // 此处为了防止本地没有Python微服务启动抛出异常，暂时注释实际请求，改为假数据返回
        /*
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(pythonAlgoUrl, request, String.class);
            JSONObject jsonObject = JSON.parseObject(response.getBody());
            System.out.println("Python 返回：" + jsonObject);
            // 这里解析返回值，并插入 route_plan 和 delivery_record
        } catch (Exception e) {
            e.printStackTrace();
        }
        */

        // 模拟生成一条批次号
        String batchNo = "BATCH" + System.currentTimeMillis();
        // 此处应将算法结果解析并落库 (RoutePlan及DeliveryRecord表)
        System.out.println("成功生成调度批次号：" + batchNo);

        return batchNo;
    }
}
