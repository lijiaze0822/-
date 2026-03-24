<template>
  <div class="page-container">
    <el-card shadow="hover">
      <div slot="header" class="card-header">
        <span>库存管理</span>
        <div>
          <el-button type="warning" size="small" @click="handleCheckWarning" :loading="checking">库存预警检查</el-button>
          <el-button type="primary" size="small" icon="el-icon-plus" @click="handleAdd">新增库存</el-button>
        </div>
      </div>

      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item><el-input v-model="query.keyword" placeholder="商品名称/编码" clearable @clear="loadData" /></el-form-item>
        <el-form-item>
          <el-select v-model="query.stationId" placeholder="所属网点" clearable @change="loadData">
            <el-option v-for="s in stations" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" icon="el-icon-search" @click="loadData">搜索</el-button></el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="goodsName" label="商品名称" width="160" />
        <el-table-column prop="goodsCode" label="编码" width="120" />
        <el-table-column label="所属网点" width="120">
          <template slot-scope="{row}">{{ getStationName(row.stationId) }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="库存数量" width="100">
          <template slot-scope="{row}">
            <span :style="{ color: row.quantity <= row.warnThreshold ? '#e74c3c' : '#606266', fontWeight: 'bold' }">{{ row.quantity }}</span>
            <span style="color:#909399"> {{ row.unit }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="warnThreshold" label="预警阈值" width="90" />
        <el-table-column label="库存状态" width="160">
          <template slot-scope="{row}">
            <el-progress :percentage="Math.min(100, Math.round(row.quantity / (row.warnThreshold * 3) * 100))"
              :color="row.quantity <= row.warnThreshold/2 ? '#e74c3c' : row.quantity <= row.warnThreshold ? '#f39c12' : '#27ae60'"
              :stroke-width="10" :show-text="false" style="margin-bottom:2px" />
            <span style="font-size:11px" :style="{color: row.quantity <= row.warnThreshold ? '#e74c3c' : '#27ae60'}">
              {{ row.quantity <= row.warnThreshold/2 ? '严重不足' : row.quantity <= row.warnThreshold ? '库存偏低' : '正常' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间" width="170" />
        <el-table-column label="操作" width="200" fixed="right">
          <template slot-scope="{row}">
            <el-button type="text" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="text" size="small" style="color:#e6a23c" @click="handleDeduct(row)">出库</el-button>
            <el-popconfirm title="确定删除吗？" @confirm="handleDelete(row.id)">
              <el-button slot="reference" type="text" size="small" style="color:#f56c6c">删除</el-button>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination background layout="total,sizes,prev,pager,next" :total="total"
        :page-size.sync="query.size" :current-page.sync="query.current"
        :page-sizes="[10,20,50]" @current-change="loadData" @size-change="loadData"
        style="margin-top:16px;text-align:right" />
    </el-card>

    <el-dialog :title="form.id?'编辑库存':'新增库存'" :visible.sync="dialogVisible" width="550px">
      <el-form ref="invForm" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="所属网点" prop="stationId">
          <el-select v-model="form.stationId" placeholder="选择网点" style="width:100%">
            <el-option v-for="s in stations" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品名称" prop="goodsName"><el-input v-model="form.goodsName" /></el-form-item>
        <el-form-item label="商品编码" prop="goodsCode"><el-input v-model="form.goodsCode" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="8"><el-form-item label="数量" prop="quantity"><el-input-number v-model="form.quantity" :min="0" style="width:100%" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="单位"><el-input v-model="form.unit" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="预警值"><el-input-number v-model="form.warnThreshold" :min="0" style="width:100%" /></el-form-item></el-col>
        </el-row>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getInventoryPage, addInventory, updateInventory, deleteInventory, deductInventory, checkStockWarnings } from '@/api/inventory'
import { getStationList } from '@/api/station'

export default {
  name: 'InventoryManagement',
  data() {
    return {
      loading: false, submitting: false, checking: false, dialogVisible: false,
      query: { current: 1, size: 10, keyword: '', stationId: null },
      tableData: [], total: 0, stations: [],
      form: { id: null, stationId: null, goodsName: '', goodsCode: '', quantity: 0, unit: '件', warnThreshold: 10 },
      rules: {
        stationId: [{ required: true, message: '请选择网点', trigger: 'change' }],
        goodsName: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
        goodsCode: [{ required: true, message: '请输入商品编码', trigger: 'blur' }],
        quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }]
      }
    }
  },
  created() { this.loadData(); this.loadStations() },
  methods: {
    async loadData() {
      this.loading = true
      try { const res = await getInventoryPage(this.query); this.tableData = res.data.records; this.total = res.data.total }
      finally { this.loading = false }
    },
    async loadStations() { const res = await getStationList(); this.stations = res.data },
    getStationName(id) { const s = this.stations.find(s => s.id === id); return s ? s.name : '-' },
    handleAdd() { this.form = { id: null, stationId: null, goodsName: '', goodsCode: '', quantity: 0, unit: '件', warnThreshold: 10 }; this.dialogVisible = true },
    handleEdit(row) { this.form = { ...row }; this.dialogVisible = true },
    handleSubmit() {
      this.$refs.invForm.validate(async valid => {
        if (!valid) return
        this.submitting = true
        try {
          if (this.form.id) await updateInventory(this.form)
          else await addInventory(this.form)
          this.$message.success('操作成功'); this.dialogVisible = false; this.loadData()
        } finally { this.submitting = false }
      })
    },
    async handleDelete(id) { await deleteInventory(id); this.$message.success('删除成功'); this.loadData() },
    handleDeduct(row) {
      this.$prompt('请输入出库数量', '库存出库', { confirmButtonText: '确定', cancelButtonText: '取消', inputPattern: /^\d+$/, inputErrorMessage: '请输入正整数' })
        .then(async ({ value }) => {
          await deductInventory(row.id, parseInt(value))
          this.$message.success('出库成功'); this.loadData()
        }).catch(() => {})
    },
    async handleCheckWarning() {
      this.checking = true
      try { const res = await checkStockWarnings(); this.$message.success(`检查完成，发现 ${res.data} 条新预警`) }
      finally { this.checking = false }
    }
  }
}
</script>

<style lang="scss" scoped>
.page-container { .card-header { display:flex; justify-content:space-between; align-items:center; } .search-form { margin-bottom:16px; } }
</style>
