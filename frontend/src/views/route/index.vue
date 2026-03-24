<template>
  <div class="page-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card shadow="hover" class="route-card">
          <div slot="header" class="card-header">
            <span><i class="el-icon-map-location" style="margin-right:6px"></i><b>路径规划</b></span>
          </div>
          <el-form label-width="80px">
            <el-form-item label="始发网点">
              <el-select v-model="startStationId" placeholder="选择始发网点" filterable style="width:100%">
                <el-option v-for="s in stations" :key="s.id" :label="s.name" :value="s.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="目的网点">
              <el-select v-model="endStationId" placeholder="选择目的网点" filterable style="width:100%">
                <el-option v-for="s in stations" :key="s.id" :label="s.name" :value="s.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="关联订单">
              <el-select v-model="linkedOrderId" placeholder="选择订单(可选)" clearable filterable style="width:100%">
                <el-option v-for="o in pendingOrders" :key="o.id" :label="o.orderNo+' - '+o.senderName+'→'+o.receiverName" :value="o.id" />
              </el-select>
            </el-form-item>
            <el-button type="primary" style="width:100%" :loading="loading" @click="handleOptimize" icon="el-icon-s-promotion">
              开始路径优化
            </el-button>
            <el-button v-if="routeResults && linkedOrderId" type="success" style="width:100%;margin-top:8px;margin-left:0"
              @click="applyToOrder" icon="el-icon-check">
              应用到订单
            </el-button>
          </el-form>

          <div v-if="noRouteFound" style="margin-top:20px">
            <el-alert title="未找到可用路径" description="两个网点之间没有可达的路线段，请先在路段管理中添加连接" type="warning" show-icon :closable="false" />
          </div>

          <div v-if="routeResults" style="margin-top:20px">
            <el-divider content-position="left">优化结果对比</el-divider>

            <div v-for="(result, key) in routeResults" :key="key" v-if="result && key !== 'stations'" class="route-result-card"
                 :class="{ active: selectedRoute === key }" @click="selectedRoute = key">
              <div class="route-title">
                <el-tag :type="routeTagType(key)" size="small" effect="dark">{{ routeLabel(key) }}</el-tag>
              </div>
              <div class="route-info">
                <div class="route-metric">
                  <span class="metric-label">距离</span>
                  <span class="metric-value">{{ result.totalDistance }} <small>km</small></span>
                </div>
                <div class="route-metric">
                  <span class="metric-label">路费</span>
                  <span class="metric-value">{{ result.totalFee }} <small>元</small></span>
                </div>
                <div class="route-metric">
                  <span class="metric-label">时长</span>
                  <span class="metric-value">{{ Math.floor(result.totalDuration/60) }}h{{ result.totalDuration%60 }}m</span>
                </div>
                <p class="route-path">
                  <i class="el-icon-position"></i>
                  {{ getPathNames(result.path).join(' → ') }}
                </p>
              </div>
            </div>
          </div>

          <!-- 三方案对比表格 -->
          <div v-if="routeResults && hasMultipleResults" style="margin-top:16px">
            <el-divider content-position="left">方案对比表</el-divider>
            <el-table :data="comparisonData" border size="small" stripe
              :header-cell-style="{background:'#f5f7fa',fontWeight:600,textAlign:'center'}"
              :cell-style="{textAlign:'center'}">
              <el-table-column prop="label" label="指标" width="80" fixed>
                <template slot-scope="{row}">
                  <b>{{ row.label }}</b>
                </template>
              </el-table-column>
              <el-table-column label="距离最短" min-width="100">
                <template slot="header">
                  <el-tag type="success" size="mini" effect="dark">距离最短</el-tag>
                </template>
                <template slot-scope="{row}">
                  <span :style="{color: row.bestKey === 'shortest' ? '#27ae60' : '', fontWeight: row.bestKey === 'shortest' ? 'bold' : ''}">
                    {{ row.shortest }}
                  </span>
                  <i v-if="row.bestKey === 'shortest'" class="el-icon-star-on" style="color:#27ae60;margin-left:4px"></i>
                </template>
              </el-table-column>
              <el-table-column label="费用最低" min-width="100">
                <template slot="header">
                  <el-tag type="warning" size="mini" effect="dark">费用最低</el-tag>
                </template>
                <template slot-scope="{row}">
                  <span :style="{color: row.bestKey === 'cheapest' ? '#f39c12' : '', fontWeight: row.bestKey === 'cheapest' ? 'bold' : ''}">
                    {{ row.cheapest }}
                  </span>
                  <i v-if="row.bestKey === 'cheapest'" class="el-icon-star-on" style="color:#f39c12;margin-left:4px"></i>
                </template>
              </el-table-column>
              <el-table-column label="综合最优" min-width="100">
                <template slot="header">
                  <el-tag size="mini" effect="dark">综合最优</el-tag>
                </template>
                <template slot-scope="{row}">
                  <span :style="{color: row.bestKey === 'balanced' ? '#2e86c1' : '', fontWeight: row.bestKey === 'balanced' ? 'bold' : ''}">
                    {{ row.balanced }}
                  </span>
                  <i v-if="row.bestKey === 'balanced'" class="el-icon-star-on" style="color:#2e86c1;margin-left:4px"></i>
                </template>
              </el-table-column>
            </el-table>
          </div>
          </div>
        </el-card>

        <!-- 路段管理 -->
        <el-card shadow="hover" class="route-card" style="margin-top:16px">
          <div slot="header" class="card-header">
            <span><i class="el-icon-connection" style="margin-right:6px"></i><b>路段管理</b></span>
            <el-button type="primary" size="mini" icon="el-icon-plus" @click="handleAddSegment">新增</el-button>
          </div>
          <el-table :data="segments" size="small" max-height="300" stripe>
            <el-table-column label="起点" width="80">
              <template slot-scope="{row}">{{ getStationName(row.startStationId) }}</template>
            </el-table-column>
            <el-table-column label="终点" width="80">
              <template slot-scope="{row}">{{ getStationName(row.endStationId) }}</template>
            </el-table-column>
            <el-table-column prop="distance" label="距离" width="60" />
            <el-table-column prop="tollFee" label="路费" width="60" />
            <el-table-column label="操作" width="80">
              <template slot-scope="{row}">
                <el-button type="text" size="mini" @click="handleEditSegment(row)">编辑</el-button>
                <el-button type="text" size="mini" style="color:#f56c6c" @click="handleDeleteSegment(row.id)">删</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card shadow="hover" class="map-card">
          <div slot="header" class="card-header">
            <span><i class="el-icon-data-line" style="margin-right:6px"></i><b>路径可视化</b></span>
            <el-tag v-if="selectedRoute && routeResults" :type="routeTagType(selectedRoute)" size="small">
              当前: {{ routeLabel(selectedRoute) }}
            </el-tag>
          </div>
          <div ref="mapChart" class="map-chart"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 路段编辑 -->
    <el-dialog :title="segmentForm.id?'编辑路段':'新增路段'" :visible.sync="segmentDialogVisible" width="500px" append-to-body>
      <el-form :model="segmentForm" label-width="80px">
        <el-form-item label="起点">
          <el-select v-model="segmentForm.startStationId" filterable style="width:100%">
            <el-option v-for="s in stations" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="终点">
          <el-select v-model="segmentForm.endStationId" filterable style="width:100%">
            <el-option v-for="s in stations" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="8"><el-form-item label="距离km"><el-input-number v-model="segmentForm.distance" :min="0" :precision="1" style="width:100%" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="路费元"><el-input-number v-model="segmentForm.tollFee" :min="0" :precision="1" style="width:100%" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="时长min"><el-input-number v-model="segmentForm.duration" :min="0" style="width:100%" /></el-form-item></el-col>
        </el-row>
      </el-form>
      <div slot="footer">
        <el-button @click="segmentDialogVisible=false">取消</el-button>
        <el-button type="primary" @click="submitSegment">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { optimizeRoute, getSegments, addSegment, updateSegment, deleteSegment } from '@/api/route'
import { getStationList } from '@/api/station'
import request from '@/utils/request'
import * as echarts from 'echarts'

export default {
  name: 'RouteOptimization',
  data() {
    return {
      loading: false,
      stations: [], segments: [], pendingOrders: [],
      startStationId: null, endStationId: null, linkedOrderId: null,
      routeResults: null, selectedRoute: 'shortest', noRouteFound: false,
      stationMap: {}, chart: null,
      segmentDialogVisible: false,
      segmentForm: { id: null, startStationId: null, endStationId: null, distance: 0, tollFee: 0, duration: 0 }
    }
  },
  computed: {
    hasMultipleResults() {
      if (!this.routeResults) return false
      return this.routeResults.shortest || this.routeResults.cheapest || this.routeResults.balanced
    },
    comparisonData() {
      if (!this.routeResults) return []
      const r = this.routeResults
      const s = r.shortest, c = r.cheapest, b = r.balanced
      const getVal = (obj, key) => obj ? obj[key] : '-'
      const findBest = (key, lower) => {
        const vals = { shortest: s ? Number(s[key]) : Infinity, cheapest: c ? Number(c[key]) : Infinity, balanced: b ? Number(b[key]) : Infinity }
        if (lower) return Object.keys(vals).reduce((a, b) => vals[a] < vals[b] ? a : b)
        return Object.keys(vals).reduce((a, b) => vals[a] > vals[b] ? a : b)
      }
      return [
        { label: '距离(km)', shortest: getVal(s, 'totalDistance'), cheapest: getVal(c, 'totalDistance'), balanced: getVal(b, 'totalDistance'), bestKey: findBest('totalDistance', true) },
        { label: '路费(元)', shortest: getVal(s, 'totalFee'), cheapest: getVal(c, 'totalFee'), balanced: getVal(b, 'totalFee'), bestKey: findBest('totalFee', true) },
        { label: '时长(min)', shortest: getVal(s, 'totalDuration'), cheapest: getVal(c, 'totalDuration'), balanced: getVal(b, 'totalDuration'), bestKey: findBest('totalDuration', true) },
        { label: '途经', shortest: s ? this.getPathNames(s.path).join('→') : '-', cheapest: c ? this.getPathNames(c.path).join('→') : '-', balanced: b ? this.getPathNames(b.path).join('→') : '-', bestKey: '' }
      ]
    }
  },
  watch: { selectedRoute() { this.renderChart() } },
  created() { this.loadStations(); this.loadSegments(); this.loadPendingOrders() },
  mounted() { this.initChart() },
  beforeDestroy() { this.chart && this.chart.dispose() },
  methods: {
    async loadStations() { const res = await getStationList(); this.stations = res.data },
    async loadSegments() { const res = await getSegments(); this.segments = res.data },
    async loadPendingOrders() {
      try {
        const res = await request.get('/order/page', { params: { current: 1, size: 50, status: 'CREATED' } })
        this.pendingOrders = res.data.records || []
      } catch (e) { /* ignore */ }
    },
    async applyToOrder() {
      const result = this.routeResults[this.selectedRoute]
      if (!result) { this.$message.warning('请先选择一个方案'); return }
      try {
        await request.put('/order', {
          id: this.linkedOrderId,
          plannedDistance: result.totalDistance,
          plannedRoute: JSON.stringify(result.path),
          originStationId: this.startStationId,
          destStationId: this.endStationId,
          freightFee: result.totalFee
        })
        this.$message.success('路径已应用到订单')
        this.loadPendingOrders()
      } catch (e) { /* handled */ }
    },
    getStationName(id) { const s = this.stations.find(s => s.id === id); return s ? s.name.replace(/[总部分部中转仓配送站分拨中心]+/g, '').trim().substring(0, 3) : id },
    initChart() {
      this.chart = echarts.init(this.$refs.mapChart)
      this.renderDefaultMap()
      window.addEventListener('resize', () => this.chart && this.chart.resize())
    },
    renderDefaultMap() {
      this.chart.setOption({
        title: { text: '物流网络拓扑图', left: 'center', textStyle: { color: '#1a5276', fontSize: 16 } },
        xAxis: { show: false, min: 110, max: 120 }, yAxis: { show: false, min: 34, max: 42 },
        series: [{ type: 'graph', layout: 'none', coordinateSystem: 'cartesian2d', data: [], links: [] }]
      })
    },
    async handleOptimize() {
      if (!this.startStationId || !this.endStationId) { this.$message.warning('请选择始发和目的网点'); return }
      if (this.startStationId === this.endStationId) { this.$message.warning('始发和目的不能相同'); return }
      this.loading = true
      this.noRouteFound = false
      try {
        const res = await optimizeRoute({ startStationId: this.startStationId, endStationId: this.endStationId, mode: 'ALL' })
        this.routeResults = res.data
        this.stationMap = res.data.stations || {}
        if (!res.data.shortest && !res.data.cheapest && !res.data.balanced) {
          this.noRouteFound = true
          this.routeResults = null
        } else {
          this.selectedRoute = 'shortest'
          this.renderChart()
        }
      } finally { this.loading = false }
    },
    renderChart() {
      if (!this.routeResults) return
      const stations = this.stationMap
      const allStations = Object.values(stations)

      const nodes = allStations.map(s => ({
        name: s.name, x: s.lng, y: s.lat, symbolSize: 16,
        itemStyle: { color: '#1a5276' },
        label: { show: true, position: 'top', fontSize: 12, fontWeight: 500 }
      }))

      const currentResult = this.routeResults[this.selectedRoute]
      let pathLinks = []
      let pathEffects = []

      if (currentResult && currentResult.path) {
        const pathIds = currentResult.path
        for (let i = 0; i < pathIds.length - 1; i++) {
          const from = stations[pathIds[i]], to = stations[pathIds[i + 1]]
          if (from && to) {
            pathLinks.push({ source: from.name, target: to.name,
              lineStyle: { color: this.routeColor(this.selectedRoute), width: 3, curveness: 0.1 } })
          }
        }
        pathIds.forEach((id, idx) => {
          const s = stations[id]
          if (s) {
            const node = nodes.find(n => n.name === s.name)
            if (node) {
              node.symbolSize = 26
              node.itemStyle.color = idx === 0 ? '#27ae60' : idx === pathIds.length - 1 ? '#e74c3c' : '#f39c12'
            }
          }
        })
        if (pathIds.length >= 2) {
          const coords = pathIds.map(id => stations[id]).filter(s => s).map(s => [s.lng, s.lat])
          pathEffects.push({
            type: 'lines', coordinateSystem: 'cartesian2d', polyline: true,
            effect: { show: true, period: 4, trailLength: 0.3, symbol: 'arrow', symbolSize: 8, color: this.routeColor(this.selectedRoute) },
            lineStyle: { width: 0 }, data: [{ coords }]
          })
        }
      }

      this.chart.setOption({
        title: { text: '路径优化可视化 - ' + this.routeLabel(this.selectedRoute), left: 'center', textStyle: { color: '#1a5276', fontSize: 16 } },
        tooltip: { trigger: 'item' },
        xAxis: { show: false, min: 110, max: 120 }, yAxis: { show: false, min: 34, max: 42 },
        series: [
          { type: 'graph', layout: 'none', coordinateSystem: 'cartesian2d', data: nodes, links: pathLinks,
            lineStyle: { curveness: 0.1 }, emphasis: { focus: 'adjacency' } },
          ...pathEffects
        ]
      }, true)
    },
    getPathNames(pathIds) {
      if (!pathIds) return []
      return pathIds.map(id => { const s = this.stationMap[id]; return s ? s.name : id })
    },
    routeLabel(key) { return { shortest: '距离最短', cheapest: '费用最低', balanced: '综合最优' }[key] || key },
    routeTagType(key) { return { shortest: 'success', cheapest: 'warning', balanced: '' }[key] || 'info' },
    routeColor(key) { return { shortest: '#27ae60', cheapest: '#f39c12', balanced: '#2e86c1' }[key] || '#2e86c1' },
    handleAddSegment() { this.segmentForm = { id: null, startStationId: null, endStationId: null, distance: 0, tollFee: 0, duration: 0 }; this.segmentDialogVisible = true },
    handleEditSegment(row) { this.segmentForm = { ...row }; this.segmentDialogVisible = true },
    async submitSegment() {
      if (this.segmentForm.id) await updateSegment(this.segmentForm)
      else await addSegment(this.segmentForm)
      this.$message.success('操作成功'); this.segmentDialogVisible = false; this.loadSegments()
    },
    async handleDeleteSegment(id) {
      await deleteSegment(id); this.$message.success('删除成功'); this.loadSegments()
    }
  }
}
</script>

<style lang="scss" scoped>
.route-card, .map-card { border-radius: 12px; border: none; }
.map-card .map-chart { height: 550px; width: 100%; }
.card-header { display:flex; justify-content:space-between; align-items:center; color: #1a5276; }

.route-result-card {
  padding: 14px; margin-bottom: 10px; border: 2px solid #ebeef5; border-radius: 10px; cursor: pointer; transition: all 0.3s;
  &:hover { border-color: #b3d8fd; box-shadow: 0 2px 12px rgba(64,158,255,0.15); }
  &.active { border-color: #409eff; background: linear-gradient(135deg, #ecf5ff, #f0f9ff); }
  .route-title { margin-bottom: 10px; }
  .route-info {
    display: flex; flex-wrap: wrap; gap: 12px;
    .route-metric {
      .metric-label { font-size: 11px; color: #909399; display: block; }
      .metric-value { font-size: 15px; font-weight: 600; color: #303133; small { font-size: 11px; color: #909399; } }
    }
    .route-path { width: 100%; font-size: 12px; color: #606266; margin-top: 4px; i { color: #2e86c1; margin-right: 4px; } }
  }
}
</style>
