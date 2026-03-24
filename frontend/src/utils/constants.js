// 订单状态
export const ORDER_STATUS = {
  CREATED: { label: '待分派', type: 'info', icon: 'el-icon-document-add' },
  ASSIGNED: { label: '已分派', type: '', icon: 'el-icon-user' },
  DISPATCHED: { label: '已发车', type: 'warning', icon: 'el-icon-truck' },
  IN_TRANSIT: { label: '运输中', type: 'warning', icon: 'el-icon-position' },
  DELIVERED: { label: '已送达', type: 'success', icon: 'el-icon-box' },
  SIGNED: { label: '已签收', type: 'success', icon: 'el-icon-success' },
  CANCELLED: { label: '已取消', type: 'danger', icon: 'el-icon-error' }
}

// 用户角色
export const USER_ROLES = {
  ADMIN: { label: '管理员', type: 'danger' },
  DISPATCHER: { label: '调度员', type: 'warning' },
  DRIVER: { label: '司机', type: 'info' }
}

// 车辆类型
export const VEHICLE_TYPES = {
  SMALL: { label: '小型', icon: 'el-icon-truck' },
  MEDIUM: { label: '中型', icon: 'el-icon-truck' },
  LARGE: { label: '大型', icon: 'el-icon-truck' }
}

// 燃料类型及默认排放因子
export const FUEL_TYPES = {
  DIESEL: { label: '柴油', emissionFactor: 2.61, fuelConsumption: 25 },
  GASOLINE: { label: '汽油', emissionFactor: 2.30, fuelConsumption: 20 },
  ELECTRIC: { label: '电动', emissionFactor: 0.581, fuelConsumption: 20 },
  HYBRID: { label: '混动', emissionFactor: 1.50, fuelConsumption: 15 }
}

// 网点类型
export const STATION_TYPES = {
  HQ: { label: '总部', type: 'danger' },
  BRANCH: { label: '分部', type: '' },
  WAREHOUSE: { label: '仓库', type: 'warning' }
}

// 司机状态
export const DRIVER_STATUS = {
  FREE: { label: '空闲', type: 'success' },
  BUSY: { label: '运输中', type: 'warning' },
  OFF: { label: '休息', type: 'info' }
}

// 车辆状态
export const VEHICLE_STATUS = {
  IDLE: { label: '空闲', type: 'success' },
  RUNNING: { label: '运输中', type: 'warning' },
  REPAIR: { label: '维修中', type: 'danger' }
}

// 预警类型
export const WARNING_TYPES = {
  TIMEOUT: { label: '运输超时', type: 'warning' },
  OVERWEIGHT: { label: '载重超标', type: 'danger' },
  LOW_STOCK: { label: '库存不足', type: '' }
}

// 预警级别
export const WARNING_LEVELS = {
  INFO: { label: '提示', type: 'info' },
  WARN: { label: '警告', type: 'warning' },
  DANGER: { label: '严重', type: 'danger' }
}

// 碳排放等级
export const CARBON_LEVELS = {
  A: { label: 'A级 (优秀)', type: 'success', min: 20 },
  B: { label: 'B级 (良好)', type: '', min: 10 },
  C: { label: 'C级 (一般)', type: 'warning', min: 0 },
  D: { label: 'D级 (待改进)', type: 'danger', min: -Infinity }
}
