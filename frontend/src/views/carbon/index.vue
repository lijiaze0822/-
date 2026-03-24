<template>
  <div class="page-container">
    <el-row :gutter="16" style="margin-bottom:20px">
      <el-col :span="6">
        <div class="carbon-stat-card" style="border-left:4px solid #e74c3c">
          <div class="stat-icon"><i class="el-icon-warning-outline" style="color:#e74c3c"></i></div>
          <div class="stat-body">
            <div class="stat-value" style="color:#e74c3c">{{ stats.totalEmission || 0 }}<small> kg</small></div>
            <div class="stat-label">总CO₂排放</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="carbon-stat-card" style="border-left:4px solid #27ae60">
          <div class="stat-icon"><i class="el-icon-circle-check" style="color:#27ae60"></i></div>
          <div class="stat-body">
            <div class="stat-value" style="color:#27ae60">{{ stats.totalReduction || 0 }}<small> kg</small></div>
            <div class="stat-label">总碳减排</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="carbon-stat-card" style="border-left:4px solid #2e86c1">
          <div class="stat-icon"><i class="el-icon-data-analysis" style="color:#2e86c1"></i></div>
          <div class="stat-body">
            <div class="stat-value" style="color:#2e86c1">{{ stats.avgReductionRate || 0 }}<small> %</small></div>
            <div class="stat-label">平均减排率</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="carbon-stat-card" style="border-left:4px solid #8e44ad">
          <div class="stat-icon"><i class="el-icon-document" style="color:#8e44ad"></i></div>
          <div class="stat-body">
            <div class="stat-value" style="color:#8e44ad">{{ stats.recordCount || 0 }}</div>
            <div class="stat-label">核算记录数</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :span="16">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="card-header">
            <span><i class="el-icon-sunny" style="margin-right:6px"></i><b>碳排放记录</b></span>
            <el-button type="success" size="small" icon="el-icon-refresh" @click="handleBatchCalc" :loading="batchLoading">
              批量核算
            </el-button>
          </div>

          <el-table :data="tableData" v-loading="loading" stripe border size="small"
            :header-cell-style="{ background: '#f5f7fa', fontWeight: 600 }">
            <el-table-column prop="orderId" label="订单ID" width="80">
              <template slot-scope="{row}">
                <el-link type="primary" @click="$router.push('/order/detail/'+row.orderId)">#{{ row.orderId }}</el-link>
              </template>
            </el-table-column>
            <el-table-column prop="distance" label="距离(km)" width="90" />
            <el-table-column prop="weight" label="重量(kg)" width="90" />
            <el-table-column prop="co2Emission" label="CO₂排放(kg)" width="110">
              <template slot-scope="{row}"><span style="color:#e74c3c;font-weight:bold">{{ row.co2Emission }}</span></template>
            </el-table-column>
            <el-table-column prop="optimizedEmission" label="优化排放(kg)" width="110">
              <template slot-scope="{row}"><span style="color:#27ae60;font-weight:bold">{{ row.optimizedEmission || '-' }}</span></template>
            </el-table-column>
            <el-table-column prop="carbonReduction" label="减排(kg)" width="90">
              <template slot-scope="{row}"><span style="color:#27ae60">{{ row.carbonReduction || '-' }}</span></template>
            </el-table-column>
            <el-table-column prop="reductionRate" label="减排率" width="90">
              <template slot-scope="{row}">
                <el-tag v-if="row.reductionRate" type="success" size="mini" effect="dark">{{ row.reductionRate }}%</el-tag>
                <span v-else style="color:#909399">-</span>
              </template>
            </el-table-column>
            <el-table-column label="碳等级" width="80">
              <template slot-scope="{row}">
                <el-tag v-if="row.reductionRate >= 20" type="success" size="mini" effect="dark">A级</el-tag>
                <el-tag v-else-if="row.reductionRate >= 10" type="" size="mini">B级</el-tag>
                <el-tag v-else-if="row.reductionRate >= 0" type="warning" size="mini">C级</el-tag>
                <el-tag v-else type="danger" size="mini">D级</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="核算时间" width="170" />
            <el-table-column label="操作" width="100" fixed="right">
              <template slot-scope="{row}">
                <el-button type="text" size="small" icon="el-icon-document" @click="viewReport(row.orderId)">报告</el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-pagination background layout="total,prev,pager,next" :total="total"
            :page-size.sync="query.size" :current-page.sync="query.current"
            @current-change="loadData" style="margin-top:16px;text-align:right" />
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card shadow="hover" class="chart-card">
          <div slot="header"><b><i class="el-icon-data-board" style="margin-right:6px"></i>排放对比</b></div>
          <div ref="compareChart" style="height:350px"></div>
        </el-card>

        <el-card shadow="hover" class="chart-card" style="margin-top:16px">
          <div slot="header"><b><i class="el-icon-odometer" style="margin-right:6px"></i>减排仪表盘</b></div>
          <div ref="gaugeChart" style="height:200px"></div>
        </el-card>

        <el-card shadow="hover" class="chart-card" style="margin-top:16px">
          <div slot="header"><b><i class="el-icon-medal" style="margin-right:6px"></i>碳等级分布</b></div>
          <div ref="levelChart" style="height:200px"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 绿色运输报告 -->
    <el-dialog title="绿色运输报告" :visible.sync="reportDialogVisible" width="700px" top="5vh">
      <div v-if="reportData" class="report-content" id="greenReport">
        <div class="report-header">
          <div class="report-logo"><i class="el-icon-sunny" style="font-size:32px;color:#27ae60"></i></div>
          <h2>绿色运输报告</h2>
          <p class="report-subtitle">GREEN TRANSPORT REPORT</p>
        </div>

        <el-descriptions title="订单信息" :column="2" border size="small" v-if="reportData.order">
          <el-descriptions-item label="订单号"><b>{{ reportData.order.orderNo }}</b></el-descriptions-item>
          <el-descriptions-item label="货物重量">{{ reportData.order.weight }} kg</el-descriptions-item>
          <el-descriptions-item label="寄件人">{{ reportData.order.senderName }}</el-descriptions-item>
          <el-descriptions-item label="收件人">{{ reportData.order.receiverName }}</el-descriptions-item>
        </el-descriptions>

        <el-descriptions title="车辆信息" :column="2" border size="small" v-if="reportData.vehicle" style="margin-top:16px">
          <el-descriptions-item label="车牌号">{{ reportData.vehicle.plateNumber }}</el-descriptions-item>
          <el-descriptions-item label="燃料类型">{{ {DIESEL:'柴油',GASOLINE:'汽油',ELECTRIC:'电动',HYBRID:'混动'}[reportData.vehicle.fuelType] }}</el-descriptions-item>
          <el-descriptions-item label="排放因子">{{ reportData.vehicle.emissionFactor }} kgCO₂/L</el-descriptions-item>
          <el-descriptions-item label="百公里油耗">{{ reportData.vehicle.fuelConsumption }} L/100km</el-descriptions-item>
        </el-descriptions>

        <el-descriptions title="碳排放核算" :column="2" border size="small" v-if="reportData.emission" style="margin-top:16px">
          <el-descriptions-item label="运输距离">{{ reportData.emission.distance }} km</el-descriptions-item>
          <el-descriptions-item label="CO₂排放量"><span class="emission-val">{{ reportData.emission.co2Emission }} kg</span></el-descriptions-item>
          <el-descriptions-item label="优化距离">{{ reportData.emission.optimizedDistance || '-' }} km</el-descriptions-item>
          <el-descriptions-item label="优化后排放"><span class="reduction-val">{{ reportData.emission.optimizedEmission || '-' }} kg</span></el-descriptions-item>
          <el-descriptions-item label="碳减排量"><span class="reduction-val">{{ reportData.emission.carbonReduction || '-' }} kg</span></el-descriptions-item>
          <el-descriptions-item label="减排率">
            <el-tag v-if="reportData.emission.reductionRate" type="success" effect="dark">{{ reportData.emission.reductionRate }}%</el-tag>
            <span v-else>-</span>
          </el-descriptions-item>
        </el-descriptions>

        <div class="formula-box" style="margin-top:20px;padding:16px;background:#f5f7fa;border-radius:8px;border-left:4px solid #2e86c1">
          <p style="color:#1a5276;font-weight:bold;margin-bottom:8px"><i class="el-icon-info"></i> 碳排放核算公式</p>
          <p style="font-size:14px;color:#303133;font-family:monospace">
            CO₂排放量(kg) = 运输距离(km) × 百公里油耗(L/100km) / 100 × 排放因子(kgCO₂/L) × 载重修正系数
          </p>
          <p style="font-size:12px;color:#606266;margin-top:6px">
            载重修正系数 = 0.7 + 0.3 × (实际载重 / 最大载重)，空车修正系数为0.7，满载为1.0
          </p>
        </div>

        <div class="green-suggestion">
          <p class="suggestion-title"><i class="el-icon-sunny"></i> 碳减排建议</p>
          <ul>
            <li>优先选用改进Dijkstra算法规划的最优路径，减少不必要的运输里程</li>
            <li>合理安排货物配载，提高车辆装载率，降低单位货物碳排放</li>
            <li>推荐使用新能源车辆替代传统燃油车，降低排放因子</li>
            <li>加强车辆维护保养，降低百公里油耗</li>
            <li>考虑多式联运方案，优化全链路碳排放</li>
          </ul>
        </div>
      </div>
      <div slot="footer">
        <el-button @click="reportDialogVisible=false">关闭</el-button>
        <el-button type="success" icon="el-icon-printer" @click="printReport">打印报告</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getCarbonPage, getCarbonStats, getCarbonReport, batchCalculateCarbon } from '@/api/carbon'
import * as echarts from 'echarts'

export default {
  name: 'CarbonFootprint',
  data() {
    return {
      loading: false, batchLoading: false, reportDialogVisible: false,
      query: { current: 1, size: 10 },
      tableData: [], total: 0,
      stats: {},
      reportData: null,
      charts: []
    }
  },
  created() { this.loadData(); this.loadStats() },
  mounted() { this.$nextTick(() => { this.initCharts() }) },
  beforeDestroy() { this.charts.forEach(c => c.dispose()) },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const res = await getCarbonPage(this.query)
        this.tableData = res.data.records
        this.total = res.data.total
        this.$nextTick(() => { this.renderCompareChart(); this.renderLevelChart() })
      } finally { this.loading = false }
    },
    async loadStats() {
      const res = await getCarbonStats()
      this.stats = res.data
      this.$nextTick(() => this.renderGaugeChart())
    },
    initCharts() {
      this.compareChart = echarts.init(this.$refs.compareChart)
      this.gaugeChart = echarts.init(this.$refs.gaugeChart)
      this.levelChart = echarts.init(this.$refs.levelChart)
      this.charts.push(this.compareChart, this.gaugeChart, this.levelChart)
      window.addEventListener('resize', () => this.charts.forEach(c => c.resize()))
    },
    renderCompareChart() {
      if (!this.compareChart || this.tableData.length === 0) return
      const data = this.tableData.slice(0, 8).reverse()
      this.compareChart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['原始排放', '优化排放'], bottom: 0 },
        grid: { top: 20, bottom: 40, left: 50, right: 10 },
        xAxis: { type: 'category', data: data.map(d => '#' + d.orderId), axisLabel: { rotate: 30, fontSize: 11 } },
        yAxis: { type: 'value', name: 'CO₂(kg)', splitLine: { lineStyle: { type: 'dashed' } } },
        series: [
          { name: '原始排放', type: 'bar', data: data.map(d => d.co2Emission),
            itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#e74c3c' }, { offset: 1, color: '#ec7063' }]), borderRadius: [4, 4, 0, 0] } },
          { name: '优化排放', type: 'bar', data: data.map(d => d.optimizedEmission || d.co2Emission),
            itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#27ae60' }, { offset: 1, color: '#2ecc71' }]), borderRadius: [4, 4, 0, 0] } }
        ]
      })
    },
    renderGaugeChart() {
      if (!this.gaugeChart) return
      const rate = parseFloat(this.stats.avgReductionRate) || 0
      this.gaugeChart.setOption({
        series: [{
          type: 'gauge', center: ['50%', '60%'], radius: '90%',
          startAngle: 200, endAngle: -20,
          min: 0, max: 100,
          progress: { show: true, width: 18, itemStyle: { color: rate > 20 ? '#27ae60' : rate > 10 ? '#f39c12' : '#e74c3c' } },
          axisLine: { lineStyle: { width: 18, color: [[1, '#f0f2f5']] } },
          axisTick: { show: false },
          splitLine: { show: false },
          axisLabel: { show: false },
          pointer: { show: false },
          detail: {
            valueAnimation: true, fontSize: 28, fontWeight: 'bold',
            formatter: '{value}%', color: rate > 20 ? '#27ae60' : rate > 10 ? '#f39c12' : '#e74c3c',
            offsetCenter: [0, '10%']
          },
          title: { fontSize: 13, color: '#909399', offsetCenter: [0, '40%'] },
          data: [{ value: rate, name: '平均减排率' }]
        }]
      })
    },
    renderLevelChart() {
      if (!this.levelChart || this.tableData.length === 0) return
      let a = 0, b = 0, c = 0, d = 0
      this.tableData.forEach(r => {
        const rate = parseFloat(r.reductionRate) || 0
        if (rate >= 20) a++
        else if (rate >= 10) b++
        else if (rate >= 0) c++
        else d++
      })
      this.levelChart.setOption({
        tooltip: { trigger: 'item' },
        color: ['#27ae60', '#2e86c1', '#f39c12', '#e74c3c'],
        series: [{ type: 'pie', radius: ['35%', '65%'],
          data: [{ name: 'A级', value: a }, { name: 'B级', value: b }, { name: 'C级', value: c }, { name: 'D级', value: d }],
          label: { formatter: '{b}: {c}', fontSize: 11 },
          itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 }
        }]
      })
    },
    async handleBatchCalc() {
      this.batchLoading = true
      try {
        const res = await batchCalculateCarbon()
        this.$message.success(`批量核算完成，新增 ${res.data} 条记录`)
        this.loadData()
        this.loadStats()
      } finally { this.batchLoading = false }
    },
    async viewReport(orderId) {
      const res = await getCarbonReport(orderId)
      this.reportData = res.data
      this.reportDialogVisible = true
    },
    printReport() {
      const content = document.getElementById('greenReport')
      if (!content) return
      const win = window.open('', '_blank')
      win.document.write(`<html><head><title>绿色运输报告</title><style>
        body { font-family: 'Microsoft YaHei', sans-serif; padding: 40px; color: #303133; }
        h2 { color: #1a5276; text-align: center; } .report-subtitle { text-align: center; color: #7f8c8d; }
        table { width: 100%; border-collapse: collapse; margin: 16px 0; }
        td, th { border: 1px solid #ddd; padding: 8px; text-align: left; }
        .green-suggestion { background: #f0f9eb; padding: 16px; border-radius: 8px; margin-top: 20px; border-left: 4px solid #67c23a; }
        .emission-val { color: #e74c3c; font-weight: bold; } .reduction-val { color: #27ae60; font-weight: bold; }
      </style></head><body>${content.innerHTML}</body></html>`)
      win.document.close()
      win.print()
    }
  }
}
</script>

<style lang="scss" scoped>
.carbon-stat-card {
  background: #fff; border-radius: 10px; padding: 18px; display: flex; align-items: center; gap: 14px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06); transition: transform 0.3s;
  &:hover { transform: translateY(-2px); }
  .stat-icon i { font-size: 28px; }
  .stat-body {
    .stat-value { font-size: 24px; font-weight: bold; small { font-size: 13px; } }
    .stat-label { font-size: 12px; color: #909399; margin-top: 2px; }
  }
}

.chart-card { border-radius: 12px; border: none; }
.card-header { display:flex; justify-content:space-between; align-items:center; color: #1a5276; }

.report-content {
  .report-header {
    text-align: center; margin-bottom: 24px; padding-bottom: 16px; border-bottom: 2px solid #1a5276;
    .report-logo { margin-bottom: 8px; }
    h2 { color: #1a5276; margin: 0; }
    .report-subtitle { color: #7f8c8d; font-size: 12px; letter-spacing: 2px; }
  }
  .emission-val { color: #e74c3c; font-weight: bold; }
  .reduction-val { color: #27ae60; font-weight: bold; }
}

.green-suggestion {
  margin-top: 20px; padding: 16px; background: #f0f9eb; border-radius: 8px; border-left: 4px solid #67c23a;
  .suggestion-title { color: #67c23a; font-weight: bold; font-size: 15px; margin-bottom: 10px; i { margin-right: 6px; } }
  ul { margin: 0; padding-left: 20px; li { color: #606266; font-size: 13px; margin: 6px 0; line-height: 1.6; } }
}
</style>
