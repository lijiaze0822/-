<template>
  <div class="page-container">
    <!-- 预警统计 -->
    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col :span="6">
        <div class="warn-stat" style="border-left:4px solid #e74c3c">
          <div class="ws-icon"><i class="el-icon-warning" style="color:#e74c3c"></i></div>
          <div class="ws-body"><div class="ws-val" style="color:#e74c3c">{{ warnStats.total || 0 }}</div><div class="ws-label">总预警数</div></div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="warn-stat" style="border-left:4px solid #f39c12">
          <div class="ws-icon"><i class="el-icon-time" style="color:#f39c12"></i></div>
          <div class="ws-body"><div class="ws-val" style="color:#f39c12">{{ warnStats.unhandled || 0 }}</div><div class="ws-label">待处理</div></div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="warn-stat" style="border-left:4px solid #27ae60">
          <div class="ws-icon"><i class="el-icon-check" style="color:#27ae60"></i></div>
          <div class="ws-body"><div class="ws-val" style="color:#27ae60">{{ warnStats.handled || 0 }}</div><div class="ws-label">已处理</div></div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="warn-stat" style="border-left:4px solid #e74c3c">
          <div class="ws-icon"><i class="el-icon-circle-close" style="color:#e74c3c"></i></div>
          <div class="ws-body"><div class="ws-val" style="color:#e74c3c">{{ warnStats.danger || 0 }}</div><div class="ws-label">严重预警</div></div>
        </div>
      </el-col>
    </el-row>

    <el-card shadow="hover">
      <div slot="header" class="card-header">
        <span><i class="el-icon-warning" style="margin-right:6px"></i>异常预警 <el-tag size="mini" type="danger" v-if="total">{{ total }}</el-tag></span>
        <div>
          <el-button type="warning" size="small" icon="el-icon-refresh" @click="handleScan" :loading="scanning">扫描预警</el-button>
        </div>
      </div>

      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item>
          <el-select v-model="query.type" placeholder="预警类型" clearable @change="loadData">
            <el-option label="运输超时" value="TIMEOUT" /><el-option label="载重超标" value="OVERWEIGHT" /><el-option label="库存不足" value="LOW_STOCK" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.handled" placeholder="处理状态" clearable @change="loadData">
            <el-option label="未处理" :value="0" /><el-option label="已处理" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" icon="el-icon-search" @click="loadData">搜索</el-button></el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="type" label="类型" width="100">
          <template slot-scope="{row}">
            <el-tag :type="row.type==='TIMEOUT'?'warning':row.type==='OVERWEIGHT'?'danger':''" size="small">
              {{ {TIMEOUT:'运输超时',OVERWEIGHT:'载重超标',LOW_STOCK:'库存不足'}[row.type] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="level" label="级别" width="80">
          <template slot-scope="{row}">
            <el-tag :type="row.level==='DANGER'?'danger':row.level==='WARN'?'warning':'info'" size="small">{{ row.level }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" show-overflow-tooltip />
        <el-table-column prop="content" label="详情" show-overflow-tooltip />
        <el-table-column prop="handled" label="状态" width="80">
          <template slot-scope="{row}">
            <el-tag :type="row.handled?'success':'danger'" size="small">{{ row.handled?'已处理':'未处理' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="预警时间" width="170" />
        <el-table-column label="操作" width="120" fixed="right">
          <template slot-scope="{row}">
            <el-button v-if="!row.handled" type="text" size="small" @click="handleProcess(row)">处理</el-button>
            <span v-else style="color:#67c23a;font-size:12px">{{ row.handleRemark || '已处理' }}</span>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination background layout="total,prev,pager,next" :total="total"
        :page-size.sync="query.size" :current-page.sync="query.current"
        @current-change="loadData" style="margin-top:16px;text-align:right" />
    </el-card>
  </div>
</template>

<script>
import { getWarningPage, handleWarning, scanWarnings } from '@/api/warning'

export default {
  name: 'WarningManagement',
  data() {
    return {
      loading: false, scanning: false,
      warnStats: {},
      query: { current: 1, size: 10, type: '', handled: null },
      tableData: [], total: 0
    }
  },
  created() { this.loadData(); this.loadStats(); this.startAutoRefresh() },
  beforeDestroy() { this.stopAutoRefresh() },
  methods: {
    async loadData() {
      this.loading = true
      try { const res = await getWarningPage(this.query); this.tableData = res.data.records; this.total = res.data.total }
      finally { this.loading = false }
    },
    async loadStats() {
      try {
        const [all, unhandled, danger] = await Promise.all([
          getWarningPage({ current: 1, size: 1 }),
          getWarningPage({ current: 1, size: 1, handled: 0 }),
          getWarningPage({ current: 1, size: 1, handled: 0 })
        ])
        this.warnStats = {
          total: all.data.total || 0,
          unhandled: unhandled.data.total || 0,
          handled: (all.data.total || 0) - (unhandled.data.total || 0),
          danger: this.tableData.filter(w => w.level === 'DANGER' && !w.handled).length
        }
      } catch (e) { /* ignore */ }
    },
    async handleScan() {
      this.scanning = true
      try {
        const res = await scanWarnings()
        this.$message.success(`扫描完成，发现 ${res.data} 条新预警`)
        this.loadData()
      } finally { this.scanning = false }
    },
    startAutoRefresh() { this._refreshTimer = setInterval(() => { this.loadData(); this.loadStats() }, 30000) },
    stopAutoRefresh() { if (this._refreshTimer) clearInterval(this._refreshTimer) },
    handleProcess(row) {
      this.$prompt('请输入处理备注', '处理预警', { confirmButtonText: '确定', cancelButtonText: '取消' })
        .then(async ({ value }) => {
          await handleWarning(row.id, value)
          this.$message.success('处理成功')
          this.loadData()
        }).catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
.warn-stat {
  background: #fff; border-radius: 10px; padding: 16px; display: flex; align-items: center; gap: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05); transition: transform 0.3s;
  &:hover { transform: translateY(-2px); }
  .ws-icon i { font-size: 26px; }
  .ws-body { .ws-val { font-size: 22px; font-weight: bold; } .ws-label { font-size: 12px; color: #909399; } }
}
.page-container { .card-header { display:flex; justify-content:space-between; align-items:center; color:#1a5276; } .search-form { margin-bottom:16px; } }
</style>
