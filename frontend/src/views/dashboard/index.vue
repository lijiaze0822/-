<template>
  <div class="dashboard-container">
    <!-- 欢迎词 -->
    <div class="welcome-bar">
      <div class="welcome-left">
        <h2>{{ greeting }}，{{ userInfo.realName || userInfo.username || '用户' }}</h2>
        <p>{{ todayStr }} | 绿色智能物流管理系统运行中</p>
      </div>
      <div class="welcome-right">
        <div class="quick-stat">
          <span>今日待处理: <b>{{ overview.inTransitOrders || 0 }}</b> 单</span>
          <span>未读预警: <b style="color:#e74c3c">{{ overview.unhandledWarnings || 0 }}</b> 条</span>
        </div>
      </div>
    </div>

    <el-row :gutter="16" class="stat-row">
      <el-col :span="4" v-for="(card, idx) in statCards" :key="card.label">
        <div class="stat-card" :style="{ background: card.gradient, animationDelay: idx * 0.08 + 's' }">
          <div class="stat-icon-bg">
            <i :class="card.icon"></i>
          </div>
          <div class="stat-info">
            <div class="stat-value">
              <span class="counter">{{ overview[card.key] || 0 }}</span>
              <span class="unit" v-if="card.unit">{{ card.unit }}</span>
            </div>
            <div class="stat-label">{{ card.label }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top:16px">
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-header">
            <span class="chart-title"><i class="el-icon-pie-chart"></i> 订单状态分布</span>
          </div>
          <div ref="orderChart" style="height:320px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-header">
            <span class="chart-title"><i class="el-icon-truck"></i> 车辆状态分布</span>
          </div>
          <div ref="vehicleChart" style="height:320px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top:16px">
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-header">
            <span class="chart-title"><i class="el-icon-location"></i> 物流网络地图</span>
          </div>
          <div ref="mapChart" style="height:400px"></div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-header">
            <span class="chart-title"><i class="el-icon-sunny"></i> 碳减排趋势</span>
          </div>
          <div ref="carbonChart" style="height:400px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-header">
            <span class="chart-title"><i class="el-icon-document"></i> 近期订单</span>
            <el-button type="text" size="small" @click="$router.push('/order')">查看全部</el-button>
          </div>
          <div v-if="recentOrders.length" class="recent-orders">
            <div v-for="o in recentOrders" :key="o.id" class="order-item" @click="$router.push('/order/detail/'+o.id)">
              <div class="order-left">
                <span class="order-no">{{ o.orderNo }}</span>
                <span class="order-info">{{ o.senderName }} → {{ o.receiverName }}</span>
              </div>
              <el-tag :type="statusTagType(o.status)" size="mini">{{ statusLabel(o.status) }}</el-tag>
            </div>
          </div>
          <el-empty v-else description="暂无订单" :image-size="60" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 第三行: 司机工作量 + 车辆利用率 -->
    <el-row :gutter="16" style="margin-top:16px">
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-header">
            <span class="chart-title"><i class="el-icon-s-custom"></i> 司机工作量</span>
          </div>
          <div ref="driverChart" style="height:300px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-header">
            <span class="chart-title"><i class="el-icon-truck"></i> 车辆使用情况</span>
          </div>
          <div ref="vehicleUtilChart" style="height:300px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { getOverview, getOrderStatus, getStationMap, getCarbonTrend, getVehicleStatus } from '@/api/dashboard'
import request from '@/utils/request'

const STATUS_MAP = {
  CREATED: '待分派', ASSIGNED: '已分派', DISPATCHED: '已发车',
  IN_TRANSIT: '运输中', DELIVERED: '已送达', SIGNED: '已签收', CANCELLED: '已取消'
}
import * as echarts from 'echarts'

export default {
  name: 'Dashboard',
  data() {
    return {
      overview: {},
      charts: [],
      recentOrders: [],
      statCards: [
        { key: 'totalOrders', label: '总订单数', icon: 'el-icon-document', gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
        { key: 'inTransitOrders', label: '运输中', icon: 'el-icon-truck', gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
        { key: 'completedOrders', label: '已完成', icon: 'el-icon-circle-check', gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
        { key: 'totalStations', label: '网点数', icon: 'el-icon-office-building', gradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' },
        { key: 'totalVehicles', label: '车辆数', icon: 'el-icon-truck', gradient: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)' },
        { key: 'totalFreight', label: '总运费(元)', icon: 'el-icon-coin', gradient: 'linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%)' }
      ]
    }
  },
  computed: {
    userInfo() { return this.$store.getters.userInfo },
    greeting() {
      const h = new Date().getHours()
      if (h < 6) return '夜深了'
      if (h < 12) return '上午好'
      if (h < 14) return '中午好'
      if (h < 18) return '下午好'
      return '晚上好'
    },
    todayStr() {
      const d = new Date()
      const weekDays = ['日', '一', '二', '三', '四', '五', '六']
      return `${d.getFullYear()}年${d.getMonth()+1}月${d.getDate()}日 星期${weekDays[d.getDay()]}`
    }
  },
  async created() {
    const [overviewRes, ordersRes] = await Promise.all([
      getOverview(),
      request.get('/dashboard/recent-orders').catch(() => ({ data: [] }))
    ])
    this.overview = overviewRes.data
    this.recentOrders = ordersRes.data || []
  },
  mounted() {
    this.$nextTick(() => {
      this.renderOrderChart()
      this.renderVehicleChart()
      this.renderMapChart()
      this.renderCarbonChart()
      this.renderDriverChart()
      this.renderVehicleUtilChart()
    })
    window.addEventListener('resize', this.handleResize)
    this._refreshTimer = setInterval(async () => {
      try {
        const res = await getOverview()
        this.overview = res.data
      } catch (e) { /* ignore */ }
    }, 30000)
  },
  beforeDestroy() {
    this.charts.forEach(c => c.dispose())
    window.removeEventListener('resize', this.handleResize)
    if (this._refreshTimer) clearInterval(this._refreshTimer)
  },
  methods: {
    handleResize() { this.charts.forEach(c => c.resize()) },
    statusLabel(s) { return STATUS_MAP[s] || s },
    async renderDriverChart() {
      const chart = echarts.init(this.$refs.driverChart)
      this.charts.push(chart)
      try {
        const res = await request.get('/dashboard/driver-workload')
        const data = res.data || []
        chart.setOption({
          tooltip: { trigger: 'axis' },
          grid: { top: 20, bottom: 30, left: 80, right: 20 },
          xAxis: { type: 'value', name: '订单数' },
          yAxis: { type: 'category', data: data.map(d => d.name) },
          series: [
            { name: '已完成', type: 'bar', data: data.map(d => d.completedOrders),
              itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [{ offset: 0, color: '#27ae60' }, { offset: 1, color: '#2ecc71' }]), borderRadius: [0, 4, 4, 0] } },
            { name: '总订单', type: 'bar', data: data.map(d => d.totalOrders),
              itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [{ offset: 0, color: '#3498db' }, { offset: 1, color: '#5dade2' }]), borderRadius: [0, 4, 4, 0] } }
          ]
        })
      } catch (e) { /* ignore */ }
    },
    async renderVehicleUtilChart() {
      const chart = echarts.init(this.$refs.vehicleUtilChart)
      this.charts.push(chart)
      try {
        const res = await request.get('/dashboard/vehicle-utilization')
        const data = res.data || []
        chart.setOption({
          tooltip: { trigger: 'axis' },
          grid: { top: 20, bottom: 50, left: 80, right: 20 },
          xAxis: { type: 'category', data: data.map(d => d.plateNumber), axisLabel: { rotate: 30, fontSize: 11 } },
          yAxis: { type: 'value', name: '次数' },
          series: [
            { name: '总运次', type: 'bar', data: data.map(d => d.totalTrips),
              itemStyle: { color: '#3498db', borderRadius: [4, 4, 0, 0] } },
            { name: '完成运次', type: 'bar', data: data.map(d => d.completedTrips),
              itemStyle: { color: '#27ae60', borderRadius: [4, 4, 0, 0] } }
          ]
        })
      } catch (e) { /* ignore */ }
    },
    statusTagType(s) {
      const m = { CREATED: 'info', ASSIGNED: '', DISPATCHED: 'warning', IN_TRANSIT: 'warning', DELIVERED: 'success', SIGNED: 'success', CANCELLED: 'danger' }
      return m[s] || 'info'
    },
    async renderOrderChart() {
      const chart = echarts.init(this.$refs.orderChart)
      this.charts.push(chart)
      const res = await getOrderStatus()
      chart.setOption({
        tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)', backgroundColor: 'rgba(255,255,255,0.95)', textStyle: { color: '#303133' }, borderColor: '#ebeef5' },
        legend: { bottom: 0, textStyle: { fontSize: 12 } },
        color: ['#95a5a6', '#3498db', '#f39c12', '#e67e22', '#2ecc71', '#27ae60', '#e74c3c'],
        series: [{ type: 'pie', radius: ['40%', '70%'], center: ['50%', '45%'],
          data: res.data,
          label: { show: true, formatter: '{b}\n{c}', fontSize: 12 },
          itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
          emphasis: { itemStyle: { shadowBlur: 20, shadowColor: 'rgba(0,0,0,0.2)' } }
        }]
      })
    },
    async renderVehicleChart() {
      const chart = echarts.init(this.$refs.vehicleChart)
      this.charts.push(chart)
      const res = await getVehicleStatus()
      chart.setOption({
        tooltip: { trigger: 'item', backgroundColor: 'rgba(255,255,255,0.95)', textStyle: { color: '#303133' }, borderColor: '#ebeef5' },
        legend: { bottom: 0 },
        color: ['#27ae60', '#f39c12', '#e74c3c'],
        series: [{ type: 'pie', radius: ['30%', '65%'], center: ['50%', '45%'],
          data: res.data, roseType: 'radius',
          label: { formatter: '{b}: {c}', fontSize: 12 },
          itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 }
        }]
      })
    },
    async renderMapChart() {
      const chart = echarts.init(this.$refs.mapChart)
      this.charts.push(chart)
      const res = await getStationMap()
      const stations = res.data
      const typeColor = { HQ: '#e74c3c', BRANCH: '#2e86c1', WAREHOUSE: '#f39c12' }
      const typeLabel = { HQ: '总部', BRANCH: '分部', WAREHOUSE: '仓库' }

      chart.setOption({
        tooltip: { trigger: 'item', formatter: p => `<b>${p.data.name}</b><br/>类型: ${typeLabel[p.data.type] || '-'}<br/>地址: ${p.data.address}`,
          backgroundColor: 'rgba(255,255,255,0.95)', textStyle: { color: '#303133' }, borderColor: '#ebeef5' },
        xAxis: { show: false, min: 110, max: 120 },
        yAxis: { show: false, min: 34, max: 42 },
        series: [{
          type: 'effectScatter', coordinateSystem: 'cartesian2d',
          symbolSize: val => val[2] === 'HQ' ? 28 : 18,
          rippleEffect: { brushType: 'stroke', scale: 3, period: 4 },
          data: stations.map(s => ({
            value: [s.lng, s.lat, s.type], name: s.name, type: s.type, address: s.address,
            itemStyle: { color: typeColor[s.type] || '#2e86c1', shadowBlur: 10, shadowColor: typeColor[s.type] }
          })),
          label: { show: true, formatter: '{b}', position: 'top', fontSize: 12, color: '#303133', fontWeight: 500 }
        }]
      })
    },
    async renderCarbonChart() {
      const chart = echarts.init(this.$refs.carbonChart)
      this.charts.push(chart)
      const res = await getCarbonTrend()
      const data = res.data || []
      chart.setOption({
        tooltip: { trigger: 'axis', backgroundColor: 'rgba(255,255,255,0.95)', textStyle: { color: '#303133' }, borderColor: '#ebeef5' },
        legend: { data: ['排放量', '减排量'], bottom: 0 },
        grid: { top: 30, bottom: 50, left: 50, right: 20 },
        xAxis: { type: 'category', data: data.map((_, i) => `#${i + 1}`), axisLabel: { rotate: 45 } },
        yAxis: { type: 'value', name: 'kg CO₂', splitLine: { lineStyle: { type: 'dashed' } } },
        series: [
          { name: '排放量', type: 'line', data: data.map(d => d.emission), smooth: true,
            areaStyle: { opacity: 0.15, color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#e74c3c' }, { offset: 1, color: 'transparent' }]) },
            itemStyle: { color: '#e74c3c' }, lineStyle: { width: 2 } },
          { name: '减排量', type: 'bar', data: data.map(d => d.reduction || 0),
            itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#27ae60' }, { offset: 1, color: '#2ecc71' }]), borderRadius: [4, 4, 0, 0] } }
        ]
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.dashboard-container {
  .stat-card {
    border-radius: 12px;
    padding: 20px;
    color: #fff;
    display: flex;
    align-items: center;
    gap: 14px;
    box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
    animation: slideUp 0.5s ease-out forwards;
    opacity: 0;
    transition: transform 0.3s;
    cursor: default;

    &:hover { transform: translateY(-3px); box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15); }

    .stat-icon-bg {
      width: 48px; height: 48px;
      background: rgba(255, 255, 255, 0.2);
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      backdrop-filter: blur(10px);

      i { font-size: 24px; }
    }

    .stat-info {
      .stat-value {
        .counter { font-size: 26px; font-weight: bold; }
        .unit { font-size: 13px; margin-left: 2px; opacity: 0.8; }
      }
      .stat-label { font-size: 13px; opacity: 0.85; margin-top: 2px; }
    }
  }

  .chart-card {
    border-radius: 12px;
    border: none;

    .chart-header {
      .chart-title {
        font-weight: bold;
        color: #1a5276;
        font-size: 15px;
        i { margin-right: 6px; }
      }
    }
  }
}

.welcome-bar {
  display: flex; justify-content: space-between; align-items: center;
  background: linear-gradient(135deg, #1a5276 0%, #2e86c1 100%);
  border-radius: 12px; padding: 20px 28px; margin-bottom: 16px; color: #fff;
  .welcome-left {
    h2 { font-size: 20px; margin-bottom: 4px; }
    p { font-size: 13px; opacity: 0.8; }
  }
  .welcome-right {
    .quick-stat {
      display: flex; gap: 20px; font-size: 14px;
      b { font-size: 18px; }
    }
  }
}

.recent-orders {
  .order-item {
    display: flex; justify-content: space-between; align-items: center;
    padding: 10px 12px; border-bottom: 1px solid #f0f2f5; cursor: pointer; transition: background 0.2s;
    &:hover { background: #fafbfc; }
    &:last-child { border-bottom: none; }
    .order-left {
      .order-no { font-size: 13px; color: #303133; font-weight: 500; display: block; }
      .order-info { font-size: 11px; color: #909399; }
    }
  }
}

.chart-header {
  display: flex; justify-content: space-between; align-items: center;
}

@keyframes slideUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
