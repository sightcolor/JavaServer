# Python 算法微服务 —— Java 端调用参考文档

本文档旨在为 Java 服务端开发人员提供清晰、准确的 API 调用规范，以便 Java 端能够顺利地将订单数据发送给 Python 算法微服务进行路径规划计算，并成功接收规划结果。

## 1. 接口基础信息

* **服务地址**: `http://localhost:5000` (如果部署在服务器，请将 localhost 替换为对应 IP)
* **API 路径**: `/algo/vrp/solve`
* **请求方式**: `POST`
* **Content-Type**: `application/json`

## 2. 请求体 (Request Body)

Java 端在发起 HTTP 请求时，需要将待规划的团购订单数据、车辆信息以及中心仓库的位置发送给算法端。请严格按照以下 JSON 格式序列化请求：

### 2.1 整体 JSON 结构

```json
{
  "depot": {
    "lng": 116.3800,
    "lat": 39.9000
  },
  "vehicles": [
    {
      "id": 1,
      "capacity": 500.0
    },
    {
      "id": 2,
      "capacity": 500.0
    }
  ],
  "nodes": [
    {
      "id": 101,
      "lng": 116.397428,
      "lat": 39.90923,
      "demand": 50.5,
      "windowStart": "2026-03-09 08:00:00",
      "windowEnd": "2026-03-09 11:30:00"
    },
    {
      "id": 102,
      ...
    }
  ]
}
```

### 2.2 字段详细说明

| 字段名称 | 类型 | 说明 | 必填 |
| :--- | :--- | :--- | :--- |
| **`depot`** | `Object` | 中心集散仓（仓库）的位置坐标。 | 是 |
| ➣ `lng` | `Double` | 仓库经度 | 是 |
| ➣ `lat` | `Double` | 仓库纬度 | 是 |
| **`vehicles`** | `Array` | 参与本次调度的可用车辆列表。 | 是 |
| ➣ `id` | `Long/Int` | 车辆唯一标识 ID | 是 |
| ➣ `capacity` | `Double` | 车辆最大承载重量/体积 | 是 |
| **`nodes`** | `Array` | 需要派送的团长订单/节点列表。 | 是 |
| ➣ `id` | `Long/Int` | 订单或团长节点的唯一标识 ID。**这很重要，算法会返回这个 ID。** | 是 |
| ➣ `lng` | `Double` | 派送点经度 | 是 |
| ➣ `lat` | `Double` | 派送点纬度 | 是 |
| ➣ `demand` | `Double` | 该节点的包裹重量/体积需求 | 是 |
| ➣ `windowStart` | `String` | 最早到达时间，固定格式：`YYYY-MM-DD HH:mm:ss` | 是 |
| ➣ `windowEnd` | `String` | 最晚到达时间，固定格式：`YYYY-MM-DD HH:mm:ss` | 是 |

---

## 3. 响应体 (Response Body)

Python 端处理完路径推演后，会同步返回规划好的 JSON 序列。Java 端需根据此结果更新数据库中的派送任务主表与明细表，并下发给前端（Admin 分发版或团长端）。

### 3.1 整体 JSON 结构

```json
{
  "status": "success",
  "routes": [
    {
      "vehicle_id": 1,
      "route_sequence": [101, 105, 102],
      "estimated_distance": 12.5
    },
    {
      "vehicle_id": 2,
      "route_sequence": [107, 108],
      "estimated_distance": 8.0
    }
  ]
}
```

### 3.2 字段详细说明

| 字段名称 | 类型 | 说明 |
| :--- | :--- | :--- |
| **`status`** | `String` | 请求处理状态，成功时固定为 `"success"`。若发生内部错误，可根据 HTTP Status 码判断。 |
| **`routes`** | `Array` | 规划出的所有车辆路线列表。 |
| ➣ `vehicle_id` | `Long/Int` | 被分配任务的车辆 ID，与请求体中传入的 `vehicles[x].id` 一致。 |
| ➣ `route_sequence` | `Array<Int>` | 该车辆负责派送的**节点访问顺序**数组。数组中的数字即请求 `nodes[x].id`。 Java 端按照数组顺序持久化即可确立派发流程。 |
| ➣ `estimated_distance`| `Double` | 算法预估的该趟车程行驶逻辑距离，供平台调度端参考。 |

## 4. Java 端调用代码示例 (Spring Boot / RestTemplate)

为方便 Java 开发者快速对接，这里提供一段基于 `RestTemplate` 或 `WebClient` 的极简调用代码示例参考：

```java
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

public class AlgoCallerService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String algoServiceUrl = "http://localhost:5000/algo/vrp/solve";

    public String dispatchOrdersToAlgo(String requestJsonStr) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        // 构建请求实例
        HttpEntity<String> requestEntity = new HttpEntity<>(requestJsonStr, headers);
        
        // 发起 POST 请求调用 Python 端算法
        ResponseEntity<String> response = restTemplate.postForEntity(
            algoServiceUrl, 
            requestEntity, 
            String.class
        );
        
        if (response.getStatusCode().is2xxSuccessful()) {
            return response.getBody(); // 获得 Python 端返回的基于车辆分配的 routes JSON
        } else {
            throw new RuntimeException("算法服务调用异常: " + response.getStatusCode());
        }
    }
}
```

## 5. 注意事项 / 开发规约
1. **网络超时处理**：由于 DRL 或启发式搜索属于计算密集型任务，当节点数 (nodes) 较多时可能会增加耗时。建议 Java 端在构建 HTTP 客户端时，**适当调大 Read Timeout (例如 10-30秒)**，避免接口提前超时熔断。
2. **兜底数据恢复**：算法目前的定位仅负责“顺序推演”（返回 ID 序列）。Java 端拿到 `route_sequence` 后，需要自己到数据库通过 ID 抓回订单明细数据呈现给前端页面。算法端不冗余返回业务文本。
