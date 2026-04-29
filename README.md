# 基于改进Dijkstra算法与碳足迹核算模型的绿色智能物流管理系统

## 一、项目简介

本系统是河北地质大学本科毕业设计项目，采用前后端分离架构，实现了绿色智能物流管理的全流程功能。系统核心创新点包括：改进Dijkstra算法实现距离-路费双权重多目标路径优化、基于载重修正的碳足迹精准核算模型、多角色RBAC权限管理体系，以及运营数据可视化看板。系统将智能路径优化、碳排放核算与物流全业务流程深度融合，实现了绿色物流管理的一体化与智能化。

## 二、技术栈

| 层级 | 技术 |
|------|------|
| 后端框架 | Spring Boot 2.7 + MyBatis Plus 3.5 |
| 安全框架 | Spring Security + JWT |
| 前端框架 | Vue.js 2.7 + Element UI 2.15 |
| 数据可视化 | ECharts 5.5 |
| 数据库 | MySQL 8.0 |
| 构建工具 | Maven 3.9 + npm |
| 运行环境 | JDK 17 + Node.js 18+ |

## 三、系统功能模块

### 1. 基础档案与权限管理模块
- RBAC三角色权限控制（管理员/调度员/司机）
- 用户管理、网点管理、车辆管理、司机管理

### 2. 智能订单生命周期管理模块
- 订单全流程：创建 → 分派 → 发车 → 运输 → 送达 → 签收
- 订单状态流转记录与追踪

### 3. 智能路径优化模块
- **经典Dijkstra算法**：按距离寻找最短路径
- **改进Dijkstra算法**：加入距离+路费双权重，支持三种优化模式：
  - 距离最短模式 (α=1.0)
  - 费用最低模式 (α=0.0)
  - 综合最优模式 (α=0.5)
- ECharts网络拓扑图可视化+动态轨迹动画

### 4. 碳足迹追踪核算模块
- 核算公式：CO₂ = 距离 × (百公里油耗/100) × 排放因子 × 载重修正系数
- 载重修正：实际油耗 = 基础油耗 × (0.7 + 0.3 × 载重率)
- 普通路线与优化路线减排数据对比
- 绿色运输报告生成

### 5. 运营数据分析看板模块
- 统计卡片：订单数/运输中/已完成/网点/车辆/预警
- 订单状态分布饼图、车辆状态玫瑰图
- 物流网络地图散点图
- 碳减排趋势折线图

### 6. 异常预警与库存联动模块
- 运输超时自动预警
- 载重超标自动预警
- 库存不足联动预警
- 预警处理与反馈

## 四、环境准备

### 1. 必需软件
- JDK 17+
- Maven 3.6+
- Node.js 18+ / npm 9+
- MySQL 8.0+

### 2. 数据库初始化
```sql
-- 执行建表脚本
source backend/src/main/resources/sql/schema.sql
```
系统首次启动会自动创建默认用户。

## 五、一键部署教程

### 1. 后端启动
```bash
cd backend
# 修改 application.yml 中的数据库连接配置
mvn spring-boot:run
# 后端运行在 http://localhost:8088
```

### 2. 前端启动
```bash
cd frontend
npm install
npm run serve
# 前端运行在 http://localhost:3000
```

### 3. 前端打包部署
```bash
cd frontend
npm run build
# 产物在 dist/ 目录，可部署到 Nginx
```

## 六、默认账号

| 角色 | 用户名 | 密码 | 权限 |
|------|--------|------|------|
| 管理员 | admin | admin123 | 全部功能 |
| 调度员 | dispatcher1 | 123456 | 订单调度、路径优化等 |
| 司机 | driver1 | 123456 | 查看分配的订单 |

## 七、项目结构

```
lta/
├── backend/                    # 后端项目
│   ├── pom.xml                 # Maven依赖
│   └── src/main/
│       ├── java/com/lta/
│       │   ├── algorithm/      # 核心算法（Dijkstra、碳足迹）
│       │   ├── config/         # 配置类
│       │   ├── controller/     # 控制器
│       │   ├── dto/            # 数据传输对象
│       │   ├── entity/         # 实体类
│       │   ├── mapper/         # MyBatis Mapper
│       │   ├── security/       # 安全配置
│       │   ├── service/        # 服务层
│       │   ├── util/           # 工具类
│       │   └── vo/             # 视图对象
│       └── resources/
│           ├── application.yml # 应用配置
│           └── sql/schema.sql  # 数据库脚本
├── frontend/                   # 前端项目
│   ├── package.json
│   ├── vue.config.js
│   └── src/
│       ├── api/                # API接口
│       ├── layout/             # 布局组件
│       ├── router/             # 路由配置
│       ├── store/              # 状态管理
│       ├── styles/             # 全局样式
│       ├── utils/              # 工具类
│       └── views/              # 页面视图
│           ├── login/          # 登录
│           ├── dashboard/      # 数据看板
│           ├── user/           # 用户管理
│           ├── station/        # 网点管理
│           ├── vehicle/        # 车辆管理
│           ├── driver/         # 司机管理
│           ├── order/          # 订单管理
│           ├── route/          # 路径优化
│           ├── carbon/         # 碳足迹核算
│           ├── warning/        # 异常预警
│           └── inventory/      # 库存管理
└── README.md
```

## 八、系统特色功能

- **自动路径规划**：订单创建时自动调用改进Dijkstra算法，计算最优路径和预计时间
- **碳排放批量核算**：一键核算所有已发车订单的碳排放量
- **绿色运输报告**：可打印的专业碳排放报告，含减排建议
- **减排仪表盘**：ECharts仪表盘动态展示平均减排率
- **预警铃铛**：顶部导航栏实时显示未处理预警数量
- **状态快捷切换**：订单列表支持RadioButton快速切换状态筛选
- **密码修改**：用户可在头部菜单自助修改密码
- **权限指令**：v-permission自定义指令控制按钮级权限
- **路段管理**：路径优化页内嵌路段CRUD管理
- **燃料联动**：车辆管理中切换燃料类型自动设置排放因子
- **数据库索引**：提供完整的索引优化SQL脚本

## 九、核心算法说明

### 改进Dijkstra算法
在经典Dijkstra基础上引入多目标权重：
- 综合权重 = α × (距离/最大距离) + (1-α) × (路费/最大路费)
- α=1.0 → 距离最短，α=0.0 → 费用最低，α=0.5 → 综合最优

### 碳足迹核算模型
- 基础公式：CO₂(kg) = 距离(km) × 油耗(L/100km) / 100 × 排放因子(kgCO₂/L)
- 载重修正系数 = 0.7 + 0.3 × (实际载重/最大载重)
- 柴油排放因子：2.61 kgCO₂/L
- 汽油排放因子：2.30 kgCO₂/L
- 电力排放因子：0.581 kgCO₂/kWh

## 十、开发分支流程（推荐）

为保证主分支稳定，建议使用 `main / dev / feature/*` 模型：

- `main`：仅保留可发布代码，不直接开发
- `dev`：日常集成分支，所有功能先合并到 `dev`
- `feature/*`：功能开发分支，例如 `feature/inventory-warning`

### 1) 初始化分支

```bash
# 基于 main 创建并推送 dev
git checkout main
git pull origin main
git checkout -b dev
git push -u origin dev
```

### 2) 开发新功能

```bash
# 从 dev 拉出功能分支
git checkout dev
git pull origin dev
git checkout -b feature/your-feature-name
```

开发完成后提交并推送：

```bash
git add .
git commit -m "feat: your feature description"
git push -u origin feature/your-feature-name
```

### 3) 合并流程

1. 提交 PR：`feature/*` → `dev`
2. 测试通过后，阶段发布时再由 `dev` → `main`
3. 发布后将 `main` 的变更回合并到 `dev`，避免分叉

### 4) 常用命名建议

- 功能：`feature/order-track`
- 修复：`fix/inventory-null-check`
- 重构：`refactor/route-service`
