
这份接口文档基于 **Spring Boot + MyBatis-Plus + JWT** 开发，遵循 RESTful 风格，完美对接 **Vue3 前端** 与 **Python 算法微服务**。

---

# 社区团购智能配送系统 —— RESTful API 完整手册

## 0. 全局约定
*   **请求根路径**: `/api`
*   **统一返回格式 (`Result`)**:
    ```json
    {
      "code": 200,          // 状态码：200(成功), 400(业务异常), 401(未登录), 403(权限不足), 500(服务器错误)
      "message": "success", // 描述信息
      "data": {}            // 数据负载（对象、数组或null）
    }
    ```
*   **安全认证**: 
    *   除登录/注册外，所有接口需在请求头携带：`Authorization: Bearer <JWT_TOKEN>`

---

## 一、 认证与基础模块 (Auth & Common)

### 1.1 用户登录
*   **路径**: `POST /api/auth/login`
*   **描述**: 获取登录 Token。
*   **请求参数 (`LoginDTO`)**:
    ```json
    {
      "username": "admin",
      "password": "123",
      "role": "ADMIN" // 可选: ADMIN, COMMANDER
    }
    ```
*   **返回数据**: 包含 `token`, `userId`, `username`, `role` 等。

### 1.2 团长注册
*   **路径**: `POST /api/auth/register`
*   **描述**: 团长自主申请入驻。申请后状态为“待审核(0)”，需管理员批准后方可登录。
*   **请求参数 (`RegisterDTO`)**:
    ```json
    {
      "username": "commander_test",
      "password": "123",
      "realName": "张大妈",
      "phone": "13811112222",
      "communityName": "幸福小区",
      "address": "XX路100号",
      "longitude": 121.47,
      "latitude": 31.23
    }
    ```

---

## 二、 团长端业务 (Commander)

### 2.1 快速上报订单 (仅重量)
*   **路径**: `POST /api/commander/order`
*   **描述**: 简单录入订单总重量。
*   **请求参数 (`OrderDTO`)**:
    ```json
    {
      "demandWeight": 100.0,
      "windowStartTime": "2026-04-18 08:00:00",
      "windowEndTime": "2026-04-18 10:00:00",
      "remark": "急件",
      "longitude": 121.47,
      "latitude": 31.23
    }
    ```

### 2.2 批量明细下订单 (含商品)
*   **路径**: `POST /api/commander/order/with-items`
*   **描述**: 选择商品及数量下单，系统自动计算总重量。
*   **请求参数 (`OrderSubmitDTO`)**:
    ```json
    {
      "windowStartTime": "2026-04-18 08:00:00",
      "windowEndTime": "2026-04-18 10:00:00",
      "items": [
        { "productId": 1, "quantity": 5 },
        { "productId": 2, "quantity": 10 }
      ]
    }
    ```

### 2.3 查询订单列表
*   **路径**: `GET /api/commander/order/page`
*   **参数**: `page`, `size`, `status` (0-待规划, 1-待配送, 2-配送中, 3-已完成)

### 2.4 获取可选商品列表
*   **路径**: `GET /api/commander/product/list`
*   **描述**: 供团长在下单时选择商品。

---

## 三、 管理员基础模块 (Admin - Core)

### 3.1 车辆管理 (Vehicle)
*   **分页查询**: `GET /api/admin/vehicle/page` (参数: `page`, `size`, `plateNo`, `driverName`, `status`)
*   **详情查询**: `GET /api/admin/vehicle/{id}`
*   **新增车辆**: `POST /api/admin/vehicle`
*   **修改车辆**: `PUT /api/admin/vehicle`
*   **删除车辆**: `DELETE /api/admin/vehicle/{id}`

### 3.2 配送中心配置 (Depot)
*   **获取信息**: `GET /api/admin/depot`
*   **更新信息**: `POST /api/admin/depot` (含名称、地址、坐标)

### 3.3 团长管理 (Commander Approval)
*   **待审核列表**: `GET /api/admin/commander/pending`
*   **审核通过**: `POST /api/admin/commander/approve/{id}`
*   **申请驳回**: `POST /api/admin/commander/reject/{id}`

### 3.4 账号管理
*   **新增管理员**: `POST /api/admin/sys-admin` (仅限超级管理员)

---

## 四、 商品与库存管理 (Product - Admin)
*   **分页查询**: `GET /api/admin/product/page`
*   **新增商品**: `POST /api/admin/product` (参数: `name`, `unit`, `weight`, `stock`)
*   **修改商品**: `PUT /api/admin/product`
*   **删除商品**: `DELETE /api/admin/product/{id}`

---

## 五、 智能调度核心 (AI Dispatch)

### 5.1 订单池查询
*   **路径**: `GET /api/admin/order/pool`
*   **描述**: 获取所有“待规划”订单，用于勾选触发调度。

### 5.2 触发 AI 路径规划
*   **路径**: `POST /api/admin/dispatch/trigger-ai`
*   **描述**: 调用 Python 算法进行一键智能分单与路线规划。
*   **请求参数 (`DispatchTriggerDTO`)**:
    ```json
    {
      "orderIds": [1, 2, 3],
      "vehicleIds": [1, 2]
    }
    ```

### 5.3 调度结果显示 (地图可视化)
*   **路径**: `GET /api/admin/dispatch/plan/{batchNo}`
    *   返回该批次下每辆车的路线序列及途经点坐标。

### 5.4 路线顺序人工微调
*   **路径**: `PUT /api/admin/dispatch/plan/adjust`
    *   支持由于交通等主观原因，手动调整节点访问次序。

---

## 六、 运维与支持模块 (Ops & Support)

### 6.1 订单明细详情
*   **路径**: `GET /api/order-item/list/{orderId}`
*   **描述**: 根据主订单ID查询其包含的商品明细（SKU、数量）。

### 6.2 配送异常上报与处理
*   **异常上报**: `POST /api/delivery-exception`
*   **异常分页**: `GET /api/delivery-exception/page`
*   **异常处理**: `PUT /api/delivery-exception/handle/{id}` (标记异常为已解决)

### 6.3 系统审计日志
*   **路径**: `GET /api/admin/log/page`
*   **描述**: 查看系统内的核心操作记录（如：谁在何时触发了调度）。

---

## 附录：核心实体字段说明

### 1. Vehicle (车辆)
* `plateNo`: 车牌
* `driverName`: 司机
* `maxCapacity`: 最大载重
* `status`: 0-维修, 1-可用, 2-任务中

### 2. Product (商品)
* `name`: 品名
* `weight`: 单件重量 (kg)
* `unit`: 单位 (箱/袋)
* `stock`: 剩余库存

### 3. Orders (订单状态)
* 0: 待规划 (刚上报)
* 1: 待配送 (已生成路线)
* 2: 配送中 (司机已出发)
* 3: 已完成 (确认送达)
