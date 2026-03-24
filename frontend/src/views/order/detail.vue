<template>
  <div class="page-container" v-loading="loading">
    <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:20px">
      <el-page-header @back="$router.back()">
        <template slot="content">
          <span style="font-weight:bold;color:#1a5276">订单详情</span>
          <el-tag v-if="order" :type="statusTagType(order.status)" size="small" style="margin-left:12px">{{ statusLabel(order.status) }}</el-tag>
        </template>
      </el-page-header>
      <el-button type="primary" size="small" icon="el-icon-printer" @click="printDetail">打印</el-button>
    </div>

    <!-- 全流程步骤条 -->
    <el-card shadow="hover" class="detail-card" style="margin-bottom:20px" v-if="order">
      <el-steps :active="statusStep" finish-status="success" align-center>
        <el-step title="创建" icon="el-icon-document-add" :description="getStepTime('CREATED')"></el-step>
        <el-step title="分派" icon="el-icon-s-custom" :description="getStepTime('ASSIGNED')"></el-step>
        <el-step title="发车" icon="el-icon-truck" :description="getStepTime('DISPATCHED')"></el-step>
        <el-step title="运输" icon="el-icon-position" :description="getStepTime('IN_TRANSIT')"></el-step>
        <el-step title="送达" icon="el-icon-box" :description="getStepTime('DELIVERED')"></el-step>
        <el-step title="签收" icon="el-icon-circle-check" :description="getStepTime('SIGNED')"
          :status="order.status==='CANCELLED'?'error':undefined"></el-step>
      </el-steps>
      <div v-if="order.status==='CANCELLED'" style="text-align:center;margin-top:8px">
        <el-tag type="danger" effect="dark">订单已取消</el-tag>
      </div>
    </el-card>

    <el-row :gutter="20" v-if="order">
      <el-col :span="16">
        <el-card shadow="hover" class="detail-card">
          <div slot="header" class="card-header"><i class="el-icon-document" style="color:#2e86c1;margin-right:6px"></i><b>订单信息</b></div>
          <el-descriptions :column="2" border size="medium">
            <el-descriptions-item label="订单号"><span style="font-weight:600;color:#1a5276">{{ order.orderNo }}</span></el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ order.createTime }}</el-descriptions-item>
            <el-descriptions-item label="寄件人">{{ order.senderName }} <span style="color:#909399">({{ order.senderPhone }})</span></el-descriptions-item>
            <el-descriptions-item label="收件人">{{ order.receiverName }} <span style="color:#909399">({{ order.receiverPhone }})</span></el-descriptions-item>
            <el-descriptions-item label="寄件地址"><i class="el-icon-location" style="color:#e67e22;margin-right:4px"></i>{{ order.senderAddress }}</el-descriptions-item>
            <el-descriptions-item label="收件地址"><i class="el-icon-location" style="color:#e74c3c;margin-right:4px"></i>{{ order.receiverAddress }}</el-descriptions-item>
            <el-descriptions-item label="货物重量"><b>{{ order.weight }}</b> kg</el-descriptions-item>
            <el-descriptions-item label="货物体积">{{ order.volume || '-' }} m³</el-descriptions-item>
            <el-descriptions-item label="货物描述" :span="2">{{ order.goodsDesc || '-' }}</el-descriptions-item>
            <el-descriptions-item label="规划距离"><b style="color:#2e86c1">{{ order.plannedDistance || '-' }}</b> km</el-descriptions-item>
            <el-descriptions-item label="运费"><b style="color:#e67e22">{{ order.freightFee || '-' }}</b> 元</el-descriptions-item>
            <el-descriptions-item label="预计送达">{{ order.estimatedTime || '-' }}</el-descriptions-item>
            <el-descriptions-item label="实际送达">{{ order.actualTime || '-' }}</el-descriptions-item>
            <el-descriptions-item label="始发网点">{{ originStation ? originStation.name : '-' }}</el-descriptions-item>
            <el-descriptions-item label="目的网点">{{ destStation ? destStation.name : '-' }}</el-descriptions-item>
            <el-descriptions-item label="司机">{{ driverInfo ? driverInfo.name + ' (' + driverInfo.phone + ')' : '-' }}</el-descriptions-item>
            <el-descriptions-item label="车辆">{{ vehicleInfo ? vehicleInfo.plateNumber + ' ' + vehicleInfo.brand : '-' }}</el-descriptions-item>
            <el-descriptions-item label="备注" :span="2">{{ order.remark || '-' }}</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- 路径地图 -->
        <el-card shadow="hover" class="detail-card" style="margin-top:16px" v-if="originStation && destStation">
          <div slot="header" class="card-header"><i class="el-icon-map-location" style="color:#2e86c1;margin-right:6px"></i><b>运输路径</b></div>
          <div ref="routeMap" style="height:280px"></div>
        </el-card>

        <!-- 操作面板 -->
        <el-card shadow="hover" class="detail-card" style="margin-top:16px" v-if="order && !['SIGNED','CANCELLED'].includes(order.status)">
          <div slot="header" class="card-header"><i class="el-icon-s-operation" style="color:#f39c12;margin-right:6px"></i><b>快捷操作</b></div>
          <div style="display:flex;gap:12px;flex-wrap:wrap">
            <el-button type="primary" size="small" icon="el-icon-s-custom" v-if="order.status==='CREATED'" @click="$router.push('/order')">去分派</el-button>
            <el-button type="warning" size="small" icon="el-icon-truck" v-if="order.status==='ASSIGNED'">发车</el-button>
            <el-button type="info" size="small" icon="el-icon-position" v-if="order.status==='DISPATCHED'">开始运输</el-button>
            <el-button type="success" size="small" icon="el-icon-box" v-if="order.status==='IN_TRANSIT'">确认送达</el-button>
            <el-button type="success" size="small" icon="el-icon-circle-check" v-if="order.status==='DELIVERED'">确认签收</el-button>
            <el-button type="primary" size="small" icon="el-icon-map-location" @click="$router.push('/route')">路径规划</el-button>
          </div>
        </el-card>

        <!-- 碳排放信息 -->
        <el-card shadow="hover" class="detail-card" style="margin-top:16px">
          <div slot="header" class="card-header">
            <div><i class="el-icon-sunny" style="color:#27ae60;margin-right:6px"></i><b>碳排放核算</b></div>
            <el-button type="success" size="small" icon="el-icon-refresh" @click="handleCalculateCarbon" :loading="calculating"
              v-if="!carbonData">计算碳排放</el-button>
          </div>
          <div v-if="carbonData">
            <el-row :gutter="16">
              <el-col :span="6">
                <div class="carbon-stat" style="border-left:3px solid #e74c3c">
                  <div class="carbon-value" style="color:#e74c3c">{{ carbonData.co2Emission }}<small>kg</small></div>
                  <div class="carbon-label">CO₂排放</div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="carbon-stat" style="border-left:3px solid #27ae60">
                  <div class="carbon-value" style="color:#27ae60">{{ carbonData.optimizedEmission || '-' }}<small>kg</small></div>
                  <div class="carbon-label">优化后排放</div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="carbon-stat" style="border-left:3px solid #2e86c1">
                  <div class="carbon-value" style="color:#2e86c1">{{ carbonData.carbonReduction || '-' }}<small>kg</small></div>
                  <div class="carbon-label">减排量</div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="carbon-stat" style="border-left:3px solid #8e44ad">
                  <div class="carbon-value" style="color:#8e44ad">{{ carbonData.reductionRate || '-' }}<small>%</small></div>
                  <div class="carbon-label">减排率</div>
                </div>
              </el-col>
            </el-row>
          </div>
          <el-empty v-else description="暂未进行碳排放核算" :image-size="60" />
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card shadow="hover" class="detail-card">
          <div slot="header" class="card-header"><i class="el-icon-time" style="color:#f39c12;margin-right:6px"></i><b>状态流转</b></div>
          <el-timeline>
            <el-timeline-item v-for="log in statusLogs" :key="log.id"
              :timestamp="log.createTime" placement="top" :size="log === statusLogs[statusLogs.length-1] ? 'large' : 'normal'"
              :type="log.toStatus==='SIGNED'?'success':log.toStatus==='CANCELLED'?'danger':'primary'"
              :icon="statusIcon(log.toStatus)">
              <div class="timeline-content">
                <p class="timeline-status"><b>{{ statusLabel(log.toStatus) }}</b></p>
                <p class="timeline-remark">{{ log.remark }}</p>
              </div>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { getOrderDetail } from '@/api/order'
import { calculateCarbon, getCarbonByOrder } from '@/api/carbon'
import * as echarts from 'echarts'

const STATUS_MAP = {
  CREATED: '待分派', ASSIGNED: '已分派', DISPATCHED: '已发车',
  IN_TRANSIT: '运输中', DELIVERED: '已送达', SIGNED: '已签收', CANCELLED: '已取消'
}

export default {
  name: 'OrderDetail',
  data() { return { loading: false, calculating: false, order: null, statusLogs: [], carbonData: null, originStation: null, destStation: null, driverInfo: null, vehicleInfo: null } },
  computed: {
    statusStep() {
      if (!this.order) return 0
      const steps = { CREATED: 0, ASSIGNED: 1, DISPATCHED: 2, IN_TRANSIT: 3, DELIVERED: 4, SIGNED: 5, CANCELLED: 5 }
      return steps[this.order.status] || 0
    }
  },
  created() { this.loadDetail() },
  beforeDestroy() { if (this._routeChart) this._routeChart.dispose() },
  methods: {
    async loadDetail() {
      this.loading = true
      try {
        const res = await getOrderDetail(this.$route.params.id)
        this.order = res.data.order
        this.statusLogs = res.data.statusLogs
        this.originStation = res.data.originStation
        this.destStation = res.data.destStation
        this.driverInfo = res.data.driver
        this.vehicleInfo = res.data.vehicle
        try {
          const carbonRes = await getCarbonByOrder(this.$route.params.id)
          this.carbonData = carbonRes.data
        } catch (e) { /* no carbon data yet */ }
        this.$nextTick(() => this.renderRouteMap())
      } finally { this.loading = false }
    },
    renderRouteMap() {
      if (!this.$refs.routeMap || !this.originStation || !this.destStation) return
      const chart = echarts.init(this.$refs.routeMap)
      const from = this.originStation
      const to = this.destStation
      chart.setOption({
        xAxis: { show: false, min: Math.min(from.lng, to.lng) - 2, max: Math.max(from.lng, to.lng) + 2 },
        yAxis: { show: false, min: Math.min(from.lat, to.lat) - 2, max: Math.max(from.lat, to.lat) + 2 },
        series: [
          { type: 'effectScatter', coordinateSystem: 'cartesian2d',
            symbolSize: 20, rippleEffect: { brushType: 'stroke', scale: 3 },
            data: [
              { value: [from.lng, from.lat], name: from.name, itemStyle: { color: '#27ae60' } },
              { value: [to.lng, to.lat], name: to.name, itemStyle: { color: '#e74c3c' } }
            ],
            label: { show: true, formatter: '{b}', position: 'top', fontSize: 13, fontWeight: 500 }
          },
          { type: 'lines', coordinateSystem: 'cartesian2d',
            effect: { show: true, period: 4, trailLength: 0.3, symbol: 'arrow', symbolSize: 8, color: '#2e86c1' },
            lineStyle: { color: '#2e86c1', width: 2, curveness: 0.2 },
            data: [{ coords: [[from.lng, from.lat], [to.lng, to.lat]] }]
          }
        ]
      })
      this._routeChart = chart
    },
    async handleCalculateCarbon() {
      this.calculating = true
      try {
        const res = await calculateCarbon(this.$route.params.id)
        this.carbonData = res.data
        this.$message.success('碳排放核算完成')
      } finally { this.calculating = false }
    },
    statusLabel(s) { return STATUS_MAP[s] || s },
    statusTagType(s) {
      const m = { CREATED: 'info', ASSIGNED: '', DISPATCHED: 'warning', IN_TRANSIT: 'warning', DELIVERED: 'success', SIGNED: 'success', CANCELLED: 'danger' }
      return m[s] || 'info'
    },
    getStepTime(status) {
      if (!this.statusLogs) return ''
      const log = this.statusLogs.find(l => l.toStatus === status)
      if (!log || !log.createTime) return ''
      return log.createTime.substring(5, 16)
    },
    printDetail() {
      window.print()
    },
    statusIcon(s) {
      const m = { CREATED: 'el-icon-document-add', ASSIGNED: 'el-icon-user', DISPATCHED: 'el-icon-truck',
        IN_TRANSIT: 'el-icon-position', DELIVERED: 'el-icon-circle-check', SIGNED: 'el-icon-success', CANCELLED: 'el-icon-error' }
      return m[s] || ''
    }
  }
}
</script>

<style lang="scss" scoped>
.detail-card {
  border-radius: 12px;
  border: none;
  .card-header {
    display: flex; justify-content: space-between; align-items: center;
    color: #1a5276;
  }
}

.carbon-stat {
  padding: 16px;
  background: #fafbfc;
  border-radius: 8px;
  .carbon-value { font-size: 24px; font-weight: bold; small { font-size: 13px; margin-left: 2px; } }
  .carbon-label { font-size: 12px; color: #909399; margin-top: 4px; }
}

.timeline-content {
  .timeline-status { font-size: 14px; color: #303133; }
  .timeline-remark { font-size: 12px; color: #909399; margin-top: 2px; }
}
</style>
