<template>
  <div class="page-container">
    <!-- 订单统计 -->
    <el-row :gutter="16" style="margin-bottom:16px" v-if="orderStats">
      <el-col :span="6">
        <div class="order-stat-card" style="border-left:4px solid #2e86c1">
          <div class="os-val" style="color:#2e86c1">{{ orderStats.total || 0 }}</div>
          <div class="os-label">总订单</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="order-stat-card" style="border-left:4px solid #f39c12">
          <div class="os-val" style="color:#f39c12">{{ orderStats.created || 0 }}</div>
          <div class="os-label">待分派</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="order-stat-card" style="border-left:4px solid #e67e22">
          <div class="os-val" style="color:#e67e22">{{ orderStats.inTransit || 0 }}</div>
          <div class="os-label">运输中</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="order-stat-card" style="border-left:4px solid #27ae60">
          <div class="os-val" style="color:#27ae60">{{ orderStats.signed || 0 }}</div>
          <div class="os-label">已签收</div>
        </div>
      </el-col>
    </el-row>

    <el-card shadow="hover">
      <div slot="header" class="card-header">
        <span><i class="el-icon-document" style="margin-right:6px"></i>订单管理</span>
        <div>
          <el-button type="success" size="small" icon="el-icon-download" @click="handleExport">导出</el-button>
          <el-button type="primary" size="small" icon="el-icon-plus" @click="handleAdd">新建订单</el-button>
        </div>
      </div>

      <!-- 状态快捷筛选 -->
      <div class="status-tabs">
        <el-radio-group v-model="query.status" size="small" @change="loadData">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="CREATED">待分派</el-radio-button>
          <el-radio-button label="ASSIGNED">已分派</el-radio-button>
          <el-radio-button label="IN_TRANSIT">运输中</el-radio-button>
          <el-radio-button label="SIGNED">已签收</el-radio-button>
          <el-radio-button label="CANCELLED">已取消</el-radio-button>
        </el-radio-group>
      </div>

      <!-- 搜索栏 -->
      <div class="search-form">
        <el-form :inline="true" :model="query">
          <el-form-item><el-input v-model="query.keyword" placeholder="订单号/寄件人/收件人" clearable @clear="loadData" prefix-icon="el-icon-search" style="width:260px" /></el-form-item>
          <el-form-item><el-button type="primary" icon="el-icon-search" @click="loadData">搜索</el-button></el-form-item>
          <el-form-item v-if="selectedIds.length">
            <el-dropdown @command="handleBatch" trigger="click">
              <el-button type="warning" size="small">批量操作 ({{ selectedIds.length }}) <i class="el-icon-arrow-down"></i></el-button>
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item command="delete" icon="el-icon-delete">批量删除</el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="tableData" v-loading="loading" stripe border @selection-change="handleSelectionChange"
        :header-cell-style="{ background: '#f5f7fa', color: '#303133', fontWeight: 600 }">
        <el-table-column type="selection" width="45" />
        <el-table-column prop="orderNo" label="订单号" width="200">
          <template slot-scope="{row}">
            <el-link type="primary" @click="$router.push('/order/detail/'+row.id)">{{ row.orderNo }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="senderName" label="寄件人" width="80" />
        <el-table-column prop="receiverName" label="收件人" width="80" />
        <el-table-column label="线路" width="180">
          <template slot-scope="{row}">
            <span v-if="row.originStationId && row.destStationId" style="font-size:12px">
              {{ getStationName(row.originStationId) }} → {{ getStationName(row.destStationId) }}
            </span>
            <span v-else style="color:#c0c4cc">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="weight" label="重量(kg)" width="85" />
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="{row}">
            <el-tag :type="statusTagType(row.status)" size="small" effect="light">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="plannedDistance" label="规划距离(km)" width="110" />
        <el-table-column prop="freightFee" label="运费(元)" width="90" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="300" fixed="right">
          <template slot-scope="{row}">
            <el-button type="text" size="small" icon="el-icon-view" @click="$router.push('/order/detail/'+row.id)">详情</el-button>
            <el-button type="text" size="small" icon="el-icon-s-custom" v-if="row.status==='CREATED'" @click="handleAssign(row)">分派</el-button>
            <el-button type="text" size="small" icon="el-icon-truck" v-if="row.status==='ASSIGNED'" @click="handleDispatch(row)">发车</el-button>
            <el-button type="text" size="small" icon="el-icon-position" v-if="row.status==='DISPATCHED'" @click="handleTransit(row)">运输</el-button>
            <el-button type="text" size="small" icon="el-icon-box" v-if="row.status==='IN_TRANSIT'" @click="handleDeliver(row)">送达</el-button>
            <el-button type="text" size="small" icon="el-icon-success" v-if="row.status==='DELIVERED'" @click="handleSign(row)">签收</el-button>
            <el-button type="text" size="small" icon="el-icon-close" style="color:#f56c6c" v-if="['CREATED','ASSIGNED'].includes(row.status)" @click="handleCancel(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination background layout="total,sizes,prev,pager,next,jumper" :total="total"
        :page-size.sync="query.size" :current-page.sync="query.current"
        :page-sizes="[10,20,50]" @current-change="loadData" @size-change="loadData"
        style="margin-top:16px;text-align:right" />
    </el-card>

    <!-- 新建订单 -->
    <el-dialog title="新建订单" :visible.sync="createDialogVisible" width="700px" top="5vh">
      <el-form ref="orderForm" :model="orderForm" :rules="orderRules" label-width="100px">
        <el-divider content-position="left"><i class="el-icon-s-custom"></i> 寄件信息</el-divider>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="寄件人" prop="senderName"><el-input v-model="orderForm.senderName" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="寄件电话" prop="senderPhone"><el-input v-model="orderForm.senderPhone" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="寄件地址" prop="senderAddress"><el-input v-model="orderForm.senderAddress" /></el-form-item>
        <el-form-item label="始发网点">
          <el-select v-model="orderForm.originStationId" placeholder="选择网点" clearable filterable style="width:100%">
            <el-option v-for="s in stations" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>

        <el-divider content-position="left"><i class="el-icon-location"></i> 收件信息</el-divider>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="收件人" prop="receiverName"><el-input v-model="orderForm.receiverName" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="收件电话" prop="receiverPhone"><el-input v-model="orderForm.receiverPhone" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="收件地址" prop="receiverAddress"><el-input v-model="orderForm.receiverAddress" /></el-form-item>
        <el-form-item label="目的网点">
          <el-select v-model="orderForm.destStationId" placeholder="选择网点" clearable filterable style="width:100%">
            <el-option v-for="s in stations" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>

        <el-divider content-position="left"><i class="el-icon-goods"></i> 货物信息</el-divider>
        <el-row :gutter="16">
          <el-col :span="8"><el-form-item label="重量(kg)" prop="weight"><el-input-number v-model="orderForm.weight" :min="0.01" :precision="2" style="width:100%" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="体积(m³)"><el-input-number v-model="orderForm.volume" :min="0" :precision="2" style="width:100%" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="运费(元)"><el-input-number v-model="orderForm.freightFee" :min="0" :precision="2" style="width:100%" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="货物描述"><el-input v-model="orderForm.goodsDesc" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="orderForm.remark" /></el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="createDialogVisible=false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitOrder">提交</el-button>
      </div>
    </el-dialog>

    <!-- 分派 -->
    <el-dialog title="分派订单" :visible.sync="assignDialogVisible" width="500px">
      <el-form label-width="80px">
        <el-form-item label="选择司机">
          <el-select v-model="assignForm.driverId" placeholder="选择空闲司机" filterable style="width:100%">
            <el-option v-for="d in drivers" :key="d.id" :label="d.name+' ('+d.phone+')'" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="选择车辆">
          <el-select v-model="assignForm.vehicleId" placeholder="选择空闲车辆" filterable style="width:100%">
            <el-option v-for="v in vehicles" :key="v.id" :label="v.plateNumber+' - '+v.brand+' (载重'+v.maxLoad+'吨)'" :value="v.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="assignDialogVisible=false">取消</el-button>
        <el-button type="primary" @click="submitAssign">确定分派</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getOrderPage, createOrder, deleteOrder, assignOrder, dispatchOrder, transitOrder, deliverOrder, signOrder, cancelOrder, getOrderStats } from '@/api/order'
import { getStationList } from '@/api/station'
import { getDriverList } from '@/api/driver'
import { getVehicleList } from '@/api/vehicle'

const STATUS_MAP = {
  CREATED: '待分派', ASSIGNED: '已分派', DISPATCHED: '已发车',
  IN_TRANSIT: '运输中', DELIVERED: '已送达', SIGNED: '已签收', CANCELLED: '已取消'
}

export default {
  name: 'OrderManagement',
  data() {
    return {
      loading: false, submitting: false, orderStats: null,
      createDialogVisible: false, assignDialogVisible: false,
      query: { current: 1, size: 10, keyword: '', status: '' },
      tableData: [], total: 0, selectedIds: [],
      stations: [], drivers: [], vehicles: [],
      orderForm: this.getEmptyOrder(),
      assignForm: { orderId: null, driverId: null, vehicleId: null },
      statusOptions: Object.entries(STATUS_MAP).map(([value, label]) => ({ value, label })),
      orderRules: {
        senderName: [{ required: true, message: '请输入寄件人', trigger: 'blur' }],
        senderPhone: [{ required: true, message: '请输入寄件电话', trigger: 'blur' },
          { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
        senderAddress: [{ required: true, message: '请输入寄件地址', trigger: 'blur' }],
        receiverName: [{ required: true, message: '请输入收件人', trigger: 'blur' }],
        receiverPhone: [{ required: true, message: '请输入收件电话', trigger: 'blur' },
          { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
        receiverAddress: [{ required: true, message: '请输入收件地址', trigger: 'blur' }],
        weight: [{ required: true, message: '请输入重量', trigger: 'blur' }]
      }
    }
  },
  created() {
    if (this.$route.query.keyword) {
      this.query.keyword = this.$route.query.keyword
    }
    this.loadData()
    this.loadStations()
    this.loadStats()
  },
  methods: {
    getEmptyOrder() {
      return { senderName: '', senderPhone: '', senderAddress: '', receiverName: '', receiverPhone: '', receiverAddress: '',
        originStationId: null, destStationId: null, weight: 1, volume: null, goodsDesc: '', freightFee: null, remark: '' }
    },
    statusLabel(s) { return STATUS_MAP[s] || s },
    statusTagType(s) {
      const m = { CREATED: 'info', ASSIGNED: '', DISPATCHED: 'warning', IN_TRANSIT: 'warning', DELIVERED: 'success', SIGNED: 'success', CANCELLED: 'danger' }
      return m[s] || 'info'
    },
    async loadData() {
      this.loading = true
      try { const res = await getOrderPage(this.query); this.tableData = res.data.records; this.total = res.data.total; this.loadStats() } finally { this.loading = false }
    },
    async loadStations() { const res = await getStationList(); this.stations = res.data },
    getStationName(id) { const s = this.stations.find(s => s.id === id); return s ? s.name : '-' },
    async loadStats() {
      try { const res = await getOrderStats(); this.orderStats = res.data } catch (e) { /* ignore */ }
    },
    handleSelectionChange(rows) { this.selectedIds = rows.map(r => r.id) },
    handleAdd() { this.orderForm = this.getEmptyOrder(); this.createDialogVisible = true },
    submitOrder() {
      this.$refs.orderForm.validate(async valid => {
        if (!valid) return
        this.submitting = true
        try { await createOrder(this.orderForm); this.$message.success('订单创建成功'); this.createDialogVisible = false; this.loadData() }
        finally { this.submitting = false }
      })
    },
    async handleAssign(row) {
      this.assignForm = { orderId: row.id, driverId: null, vehicleId: null }
      const [dRes, vRes] = await Promise.all([getDriverList({ status: 'FREE' }), getVehicleList({ status: 'IDLE' })])
      this.drivers = dRes.data; this.vehicles = vRes.data
      this.assignDialogVisible = true
    },
    async submitAssign() {
      if (!this.assignForm.driverId || !this.assignForm.vehicleId) { this.$message.warning('请选择司机和车辆'); return }
      await assignOrder(this.assignForm.orderId, { driverId: this.assignForm.driverId, vehicleId: this.assignForm.vehicleId })
      this.$message.success('分派成功'); this.assignDialogVisible = false; this.loadData()
    },
    async handleDispatch(row) { await dispatchOrder(row.id); this.$message.success('已发车'); this.loadData() },
    async handleTransit(row) { await transitOrder(row.id); this.$message.success('开始运输'); this.loadData() },
    async handleDeliver(row) { await deliverOrder(row.id); this.$message.success('已送达'); this.loadData() },
    async handleSign(row) { await signOrder(row.id); this.$message.success('签收成功'); this.loadData() },
    async handleCancel(row) {
      this.$confirm('确定取消此订单?', '提示', { type: 'warning' }).then(async () => {
        await cancelOrder(row.id); this.$message.success('已取消'); this.loadData()
      }).catch(() => {})
    },
    handleExport() {
      const status = this.query.status || ''
      window.open(`/api/export/orders?status=${status}`, '_blank')
    },
    async handleBatch(cmd) {
      if (cmd === 'delete') {
        this.$confirm(`确定删除选中的 ${this.selectedIds.length} 条订单?`, '批量删除', { type: 'warning' }).then(async () => {
          for (const id of this.selectedIds) { await deleteOrder(id) }
          this.$message.success('批量删除成功')
          this.loadData()
        }).catch(() => {})
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.order-stat-card {
  background: #fff; border-radius: 10px; padding: 16px 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05); transition: transform 0.3s;
  &:hover { transform: translateY(-2px); }
  .os-val { font-size: 28px; font-weight: bold; }
  .os-label { font-size: 13px; color: #909399; margin-top: 2px; }
}
.page-container {
  .card-header { display:flex; justify-content:space-between; align-items:center; font-weight:bold; color:#1a5276; }
  .status-tabs { margin-bottom: 16px; }
}
</style>
