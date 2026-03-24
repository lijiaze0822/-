-- 绿色智能物流管理系统 索引优化脚本
USE green_logistics;

CREATE INDEX idx_user_username ON sys_user(username);
CREATE INDEX idx_user_role ON sys_user(role);

CREATE INDEX idx_station_code ON station(code);
CREATE INDEX idx_station_type ON station(type);
CREATE INDEX idx_station_status ON station(status);

CREATE INDEX idx_vehicle_plate ON vehicle(plate_number);
CREATE INDEX idx_vehicle_status ON vehicle(status);
CREATE INDEX idx_vehicle_station ON vehicle(station_id);

CREATE INDEX idx_driver_user ON driver(user_id);
CREATE INDEX idx_driver_status ON driver(status);
CREATE INDEX idx_driver_station ON driver(station_id);

CREATE INDEX idx_segment_start ON route_segment(start_station_id);
CREATE INDEX idx_segment_end ON route_segment(end_station_id);

CREATE INDEX idx_order_no ON logistics_order(order_no);
CREATE INDEX idx_order_status ON logistics_order(status);
CREATE INDEX idx_order_driver ON logistics_order(driver_id);
CREATE INDEX idx_order_vehicle ON logistics_order(vehicle_id);
CREATE INDEX idx_order_origin ON logistics_order(origin_station_id);
CREATE INDEX idx_order_dest ON logistics_order(dest_station_id);
CREATE INDEX idx_order_create_time ON logistics_order(create_time);

CREATE INDEX idx_status_log_order ON order_status_log(order_id);

CREATE INDEX idx_carbon_order ON carbon_emission(order_id);
CREATE INDEX idx_carbon_vehicle ON carbon_emission(vehicle_id);

CREATE INDEX idx_inventory_station ON inventory(station_id);
CREATE INDEX idx_inventory_code ON inventory(goods_code);

CREATE INDEX idx_warning_type ON warning_record(type);
CREATE INDEX idx_warning_handled ON warning_record(handled);
CREATE INDEX idx_warning_related ON warning_record(related_id, related_type);
