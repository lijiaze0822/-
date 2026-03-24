-- 绿色智能物流管理系统 数据库建表脚本
CREATE DATABASE IF NOT EXISTS green_logistics DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE green_logistics;

-- ==================== 用户与权限 ====================

CREATE TABLE sys_user (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    password    VARCHAR(200) NOT NULL COMMENT '密码(BCrypt)',
    real_name   VARCHAR(50)  COMMENT '真实姓名',
    phone       VARCHAR(20)  COMMENT '手机号',
    email       VARCHAR(100) COMMENT '邮箱',
    role        VARCHAR(20)  NOT NULL DEFAULT 'DISPATCHER' COMMENT '角色: ADMIN/DISPATCHER/DRIVER',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 0禁用 1启用',
    avatar      VARCHAR(255) COMMENT '头像URL',
    deleted     TINYINT      NOT NULL DEFAULT 0,
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '系统用户表';

-- ==================== 网点管理 ====================

CREATE TABLE station (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL COMMENT '网点名称',
    code        VARCHAR(50)  NOT NULL UNIQUE COMMENT '网点编号',
    address     VARCHAR(255) NOT NULL COMMENT '详细地址',
    lng         DOUBLE       COMMENT '经度',
    lat         DOUBLE       COMMENT '纬度',
    contact     VARCHAR(50)  COMMENT '联系人',
    phone       VARCHAR(20)  COMMENT '联系电话',
    type        VARCHAR(20)  NOT NULL DEFAULT 'BRANCH' COMMENT '类型: HQ总部/BRANCH分部/WAREHOUSE仓库',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 0停用 1启用',
    deleted     TINYINT      NOT NULL DEFAULT 0,
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '物流网点表';

-- ==================== 车辆管理 ====================

CREATE TABLE vehicle (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    plate_number     VARCHAR(20)  NOT NULL UNIQUE COMMENT '车牌号',
    type             VARCHAR(30)  NOT NULL COMMENT '车辆类型: SMALL小型/MEDIUM中型/LARGE大型',
    brand            VARCHAR(50)  COMMENT '品牌型号',
    max_load         DECIMAL(10,2) NOT NULL COMMENT '最大载重(吨)',
    fuel_type        VARCHAR(20)  NOT NULL DEFAULT 'DIESEL' COMMENT '燃料类型: DIESEL柴油/GASOLINE汽油/ELECTRIC电动/HYBRID混动',
    emission_factor  DECIMAL(10,4) NOT NULL DEFAULT 2.6100 COMMENT '排放因子(kgCO2/L或kgCO2/kWh)',
    fuel_consumption DECIMAL(10,2) NOT NULL DEFAULT 30.00 COMMENT '百公里油耗(L/100km)或电耗',
    status           VARCHAR(20)  NOT NULL DEFAULT 'IDLE' COMMENT '状态: IDLE空闲/RUNNING运输中/REPAIR维修中',
    station_id       BIGINT       COMMENT '所属网点ID',
    deleted          TINYINT      NOT NULL DEFAULT 0,
    create_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (station_id) REFERENCES station(id)
) COMMENT '车辆表';

-- ==================== 司机管理 ====================

CREATE TABLE driver (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id        BIGINT       COMMENT '关联用户ID',
    name           VARCHAR(50)  NOT NULL COMMENT '姓名',
    phone          VARCHAR(20)  NOT NULL COMMENT '手机号',
    id_card        VARCHAR(20)  COMMENT '身份证号',
    license_number VARCHAR(30)  COMMENT '驾驶证号',
    license_type   VARCHAR(10)  DEFAULT 'B2' COMMENT '准驾车型',
    status         VARCHAR(20)  NOT NULL DEFAULT 'FREE' COMMENT '状态: FREE空闲/BUSY运输中/OFF休息',
    station_id     BIGINT       COMMENT '所属网点ID',
    deleted        TINYINT      NOT NULL DEFAULT 0,
    create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id)    REFERENCES sys_user(id),
    FOREIGN KEY (station_id) REFERENCES station(id)
) COMMENT '司机表';

-- ==================== 路线与路段 ====================

CREATE TABLE route_segment (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    start_station_id BIGINT     NOT NULL COMMENT '起始网点ID',
    end_station_id   BIGINT     NOT NULL COMMENT '终止网点ID',
    distance       DECIMAL(10,2) NOT NULL COMMENT '距离(km)',
    toll_fee       DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '路费(元)',
    duration       INT          DEFAULT 0 COMMENT '预估时长(分钟)',
    deleted        TINYINT      NOT NULL DEFAULT 0,
    create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (start_station_id) REFERENCES station(id),
    FOREIGN KEY (end_station_id)   REFERENCES station(id),
    UNIQUE KEY uk_segment (start_station_id, end_station_id)
) COMMENT '路线段表(图的边)';

-- ==================== 订单管理 ====================

CREATE TABLE logistics_order (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no         VARCHAR(30)  NOT NULL UNIQUE COMMENT '订单编号',
    sender_name      VARCHAR(50)  NOT NULL COMMENT '寄件人',
    sender_phone     VARCHAR(20)  NOT NULL COMMENT '寄件人电话',
    sender_address   VARCHAR(255) NOT NULL COMMENT '寄件地址',
    receiver_name    VARCHAR(50)  NOT NULL COMMENT '收件人',
    receiver_phone   VARCHAR(20)  NOT NULL COMMENT '收件人电话',
    receiver_address VARCHAR(255) NOT NULL COMMENT '收件地址',
    weight           DECIMAL(10,2) NOT NULL DEFAULT 1.00 COMMENT '货物重量(kg)',
    volume           DECIMAL(10,2) COMMENT '货物体积(m3)',
    goods_desc       VARCHAR(255) COMMENT '货物描述',
    origin_station_id  BIGINT    COMMENT '始发网点',
    dest_station_id    BIGINT    COMMENT '目的网点',
    status           VARCHAR(20)  NOT NULL DEFAULT 'CREATED' COMMENT '状态: CREATED/ASSIGNED/DISPATCHED/IN_TRANSIT/DELIVERED/SIGNED/CANCELLED',
    dispatcher_id    BIGINT       COMMENT '调度员ID',
    driver_id        BIGINT       COMMENT '司机ID',
    vehicle_id       BIGINT       COMMENT '车辆ID',
    planned_distance DECIMAL(10,2) COMMENT '规划距离(km)',
    actual_distance  DECIMAL(10,2) COMMENT '实际距离(km)',
    planned_route    TEXT         COMMENT '规划路线JSON(网点ID列表)',
    freight_fee      DECIMAL(10,2) COMMENT '运费(元)',
    estimated_time   DATETIME     COMMENT '预计送达时间',
    actual_time      DATETIME     COMMENT '实际送达时间',
    remark           VARCHAR(500) COMMENT '备注',
    deleted          TINYINT      NOT NULL DEFAULT 0,
    create_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (origin_station_id) REFERENCES station(id),
    FOREIGN KEY (dest_station_id)   REFERENCES station(id),
    FOREIGN KEY (dispatcher_id)     REFERENCES sys_user(id),
    FOREIGN KEY (driver_id)         REFERENCES driver(id),
    FOREIGN KEY (vehicle_id)        REFERENCES vehicle(id)
) COMMENT '物流订单表';

-- ==================== 订单状态流转记录 ====================

CREATE TABLE order_status_log (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id    BIGINT      NOT NULL COMMENT '订单ID',
    from_status VARCHAR(20) COMMENT '原状态',
    to_status   VARCHAR(20) NOT NULL COMMENT '新状态',
    operator_id BIGINT      COMMENT '操作人ID',
    remark      VARCHAR(255) COMMENT '备注',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES logistics_order(id)
) COMMENT '订单状态流转记录表';

-- ==================== 碳排放记录 ====================

CREATE TABLE carbon_emission (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id        BIGINT        NOT NULL COMMENT '订单ID',
    vehicle_id      BIGINT        COMMENT '车辆ID',
    distance        DECIMAL(10,2) NOT NULL COMMENT '运输距离(km)',
    weight          DECIMAL(10,2) NOT NULL COMMENT '货物重量(kg)',
    emission_factor DECIMAL(10,4) NOT NULL COMMENT '排放因子',
    fuel_consumption DECIMAL(10,2) NOT NULL COMMENT '百公里油耗',
    co2_emission    DECIMAL(10,4) NOT NULL COMMENT 'CO2排放量(kg)',
    optimized_distance  DECIMAL(10,2) COMMENT '优化后距离(km)',
    optimized_emission  DECIMAL(10,4) COMMENT '优化后CO2排放(kg)',
    carbon_reduction    DECIMAL(10,4) COMMENT '碳减排量(kg)',
    reduction_rate      DECIMAL(5,2)  COMMENT '减排率(%)',
    create_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id)  REFERENCES logistics_order(id),
    FOREIGN KEY (vehicle_id) REFERENCES vehicle(id)
) COMMENT '碳排放记录表';

-- ==================== 仓库库存 ====================

CREATE TABLE inventory (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    station_id  BIGINT       NOT NULL COMMENT '仓库网点ID',
    goods_name  VARCHAR(100) NOT NULL COMMENT '商品名称',
    goods_code  VARCHAR(50)  NOT NULL COMMENT '商品编码',
    quantity    INT          NOT NULL DEFAULT 0 COMMENT '库存数量',
    unit        VARCHAR(20)  DEFAULT '件' COMMENT '单位',
    warn_threshold INT       DEFAULT 10 COMMENT '预警阈值',
    deleted     TINYINT      NOT NULL DEFAULT 0,
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (station_id) REFERENCES station(id)
) COMMENT '仓库库存表';

-- ==================== 库存变动日志 ====================

CREATE TABLE inventory_log (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    inventory_id    BIGINT       NOT NULL COMMENT '库存记录ID',
    goods_name      VARCHAR(100) COMMENT '商品名称',
    operation_type  VARCHAR(20)  NOT NULL COMMENT '操作类型: IN入库/OUT出库/ADJUST调整',
    quantity        INT          NOT NULL COMMENT '变动数量',
    before_quantity INT          COMMENT '变动前数量',
    after_quantity  INT          COMMENT '变动后数量',
    operator_id     BIGINT       COMMENT '操作人ID',
    remark          VARCHAR(255) COMMENT '备注',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (inventory_id) REFERENCES inventory(id)
) COMMENT '库存变动日志表';

-- ==================== 异常预警记录 ====================

CREATE TABLE warning_record (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    type         VARCHAR(30)  NOT NULL COMMENT '预警类型: TIMEOUT超时/OVERWEIGHT超重/LOW_STOCK库存不足',
    level        VARCHAR(10)  NOT NULL DEFAULT 'WARN' COMMENT '级别: INFO/WARN/DANGER',
    title        VARCHAR(100) NOT NULL COMMENT '预警标题',
    content      VARCHAR(500) COMMENT '预警内容',
    related_id   BIGINT       COMMENT '关联ID(订单/库存)',
    related_type VARCHAR(30)  COMMENT '关联类型: ORDER/INVENTORY',
    handled      TINYINT      NOT NULL DEFAULT 0 COMMENT '是否已处理',
    handler_id   BIGINT       COMMENT '处理人ID',
    handle_time  DATETIME     COMMENT '处理时间',
    handle_remark VARCHAR(255) COMMENT '处理备注',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) COMMENT '异常预警记录表';

-- ==================== 初始数据 ====================
-- 注意: 用户数据由系统启动时自动初始化(DataInitializer)
-- 默认账号: admin/admin123, dispatcher1/123456, driver1/123456

INSERT INTO station (name, code, address, lng, lat, type, status) VALUES
('北京总部仓',   'BJ-HQ-001',  '北京市朝阳区物流园A区',       116.4074, 39.9042, 'HQ',        1),
('天津分拨中心', 'TJ-BR-001',  '天津市滨海新区物流基地',      117.1907, 39.1256, 'BRANCH',    1),
('石家庄中转仓', 'SJZ-WH-001', '石家庄市裕华区物流产业园',    114.5149, 38.0428, 'WAREHOUSE', 1),
('济南配送站',   'JN-BR-001',  '济南市历下区物流中心',        117.0009, 36.6758, 'BRANCH',    1),
('郑州分拨中心', 'ZZ-BR-001',  '郑州市中原区物流枢纽',        113.6254, 34.7466, 'BRANCH',    1),
('太原中转仓',   'TY-WH-001',  '太原市小店区物流园',          112.5489, 37.8706, 'WAREHOUSE', 1);

INSERT INTO route_segment (start_station_id, end_station_id, distance, toll_fee, duration) VALUES
(1, 2,  130.0,  65.0,  90),
(2, 1,  130.0,  65.0,  90),
(1, 3,  285.0, 140.0, 180),
(3, 1,  285.0, 140.0, 180),
(1, 6,  510.0, 250.0, 330),
(6, 1,  510.0, 250.0, 330),
(2, 4,  350.0, 170.0, 240),
(4, 2,  350.0, 170.0, 240),
(3, 5,  450.0, 220.0, 300),
(5, 3,  450.0, 220.0, 300),
(3, 6,  240.0, 120.0, 160),
(6, 3,  240.0, 120.0, 160),
(4, 5,  470.0, 230.0, 320),
(5, 4,  470.0, 230.0, 320),
(1, 4,  420.0, 200.0, 280),
(4, 1,  420.0, 200.0, 280),
(2, 3,  380.0, 185.0, 250),
(3, 2,  380.0, 185.0, 250);

INSERT INTO vehicle (plate_number, type, brand, max_load, fuel_type, emission_factor, fuel_consumption, status, station_id) VALUES
('京A12345', 'LARGE',  '东风天龙', 20.00, 'DIESEL',   2.6100, 35.00, 'IDLE', 1),
('津B67890', 'MEDIUM', '江淮骏铃', 10.00, 'DIESEL',   2.6100, 25.00, 'IDLE', 2),
('冀C11111', 'SMALL',  '福田欧马可', 5.00, 'DIESEL',  2.6100, 18.00, 'IDLE', 3),
('鲁D22222', 'MEDIUM', '解放J6L',  12.00, 'DIESEL',   2.6100, 28.00, 'IDLE', 4),
('豫E33333', 'LARGE',  '陕汽德龙', 25.00, 'DIESEL',   2.6100, 38.00, 'IDLE', 5),
('晋F44444', 'SMALL',  '比亚迪T5',  3.00, 'ELECTRIC', 0.5810,  20.00, 'IDLE', 6);

INSERT INTO driver (user_id, name, phone, license_number, license_type, status, station_id) VALUES
(3, '李四', '13800000003', 'D370100001', 'B2', 'FREE', 1);

INSERT INTO inventory (station_id, goods_name, goods_code, quantity, unit, warn_threshold) VALUES
(1, '电子产品-手机',   'GOODS-001', 500, '件', 50),
(1, '电子产品-平板',   'GOODS-002', 200, '件', 30),
(3, '日用百货-洗衣液', 'GOODS-003', 1000, '箱', 100),
(3, '食品-方便面',     'GOODS-004', 800, '箱', 80),
(5, '建材-水泥',       'GOODS-005', 2000, '吨', 200);
