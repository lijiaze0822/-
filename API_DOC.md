# 绿色智能物流管理系统 - API接口文档

> 基础路径：`http://localhost:8088/api`  
> 认证方式：Bearer Token（JWT）  
> 请求/响应格式：JSON

## 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

---

## 一、认证模块 `/api/auth`

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|:---:|
| POST | `/auth/login` | 用户登录 | 否 |
| GET | `/auth/info` | 获取当前用户信息 | 是 |

### POST /auth/login
```json
{ "username": "admin", "password": "admin123" }
```

---

## 二、用户管理 `/api/user`（仅管理员）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/user/page?current=1&size=10&keyword=&role=` | 分页查询 |
| POST | `/user` | 新增用户 |
| PUT | `/user` | 编辑用户 |
| DELETE | `/user/{id}` | 删除用户 |
| GET | `/user/{id}` | 用户详情 |

---

## 三、网点管理 `/api/station`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/station/page?current=1&size=10&keyword=&type=` | 分页查询 |
| GET | `/station/list` | 全部启用网点列表 |
| POST | `/station` | 新增网点 |
| PUT | `/station` | 编辑网点 |
| DELETE | `/station/{id}` | 删除网点 |

---

## 四、车辆管理 `/api/vehicle`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/vehicle/page?current=1&size=10&keyword=&status=` | 分页查询 |
| GET | `/vehicle/list?status=IDLE` | 车辆列表 |
| POST | `/vehicle` | 新增车辆 |
| PUT | `/vehicle` | 编辑车辆 |
| DELETE | `/vehicle/{id}` | 删除车辆 |

---

## 五、司机管理 `/api/driver`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/driver/page?current=1&size=10&keyword=&status=` | 分页查询 |
| GET | `/driver/list?status=FREE` | 司机列表 |
| POST | `/driver` | 新增司机 |
| PUT | `/driver` | 编辑司机 |
| DELETE | `/driver/{id}` | 删除司机 |

---

## 六、订单管理 `/api/order`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/order/page?current=1&size=10&keyword=&status=` | 分页查询 |
| POST | `/order` | 创建订单（自动路径规划） |
| PUT | `/order` | 编辑订单 |
| DELETE | `/order/{id}` | 删除订单 |
| GET | `/order/{id}` | 订单详情（含状态日志） |
| POST | `/order/assign/{id}?driverId=&vehicleId=` | 分派订单 |
| POST | `/order/dispatch/{id}` | 发车 |
| POST | `/order/transit/{id}` | 开始运输 |
| POST | `/order/deliver/{id}` | 送达 |
| POST | `/order/sign/{id}` | 签收 |
| POST | `/order/cancel/{id}` | 取消 |
| GET | `/order/stats` | 订单统计 |

---

## 七、路径优化 `/api/route`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/route/optimize?startStationId=1&endStationId=4&mode=ALL` | 路径优化（ALL/SHORTEST/CHEAPEST/BALANCED） |
| GET | `/route/segments` | 路段列表 |
| POST | `/route/segment` | 新增路段 |
| PUT | `/route/segment` | 编辑路段 |
| DELETE | `/route/segment/{id}` | 删除路段 |

---

## 八、碳足迹核算 `/api/carbon`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/carbon/calculate/{orderId}` | 单订单碳排放核算 |
| POST | `/carbon/batch-calculate` | 批量核算 |
| GET | `/carbon/page?current=1&size=10` | 核算记录分页 |
| GET | `/carbon/order/{orderId}` | 订单碳排放记录 |
| GET | `/carbon/stats` | 碳排放统计 |
| GET | `/carbon/report/{orderId}` | 绿色运输报告 |

---

## 九、异常预警 `/api/warning`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/warning/page?current=1&size=10&type=&handled=` | 预警记录分页 |
| POST | `/warning/handle/{id}?remark=` | 处理预警 |
| POST | `/warning/scan` | 扫描预警 |

---

## 十、库存管理 `/api/inventory`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/inventory/page?current=1&size=10&keyword=&stationId=` | 分页查询 |
| POST | `/inventory` | 新增库存 |
| PUT | `/inventory` | 编辑库存 |
| DELETE | `/inventory/{id}` | 删除库存 |
| POST | `/inventory/deduct/{id}?quantity=10` | 出库扣减 |
| POST | `/inventory/check-warning` | 库存预警检查 |
| GET | `/inventory/logs/{inventoryId}` | 库存变动日志 |

---

## 十一、数据看板 `/api/dashboard`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/dashboard/overview` | 概览统计 |
| GET | `/dashboard/order-status` | 订单状态分布 |
| GET | `/dashboard/station-map` | 网点地图数据 |
| GET | `/dashboard/carbon-trend` | 碳减排趋势 |
| GET | `/dashboard/vehicle-status` | 车辆状态分布 |
| GET | `/dashboard/recent-orders` | 近期订单 |
| GET | `/dashboard/driver-workload` | 司机工作量 |
| GET | `/dashboard/vehicle-utilization` | 车辆利用率 |
| GET | `/dashboard/driver-stats` | 司机统计 |

---

## 十二、数据导出 `/api/export`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/export/orders?status=` | 导出订单CSV |

---

## 十三、测试数据 `/api/test-data`（仅管理员）

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/test-data/generate-orders?count=10` | 生成测试订单 |
