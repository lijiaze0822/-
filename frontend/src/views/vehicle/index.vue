<template>
  <div class="page-container">
    <el-card shadow="hover">
      <div slot="header" class="card-header">
        <span><i class="el-icon-truck" style="margin-right:6px"></i>车辆管理</span>
        <el-button type="primary" size="small" icon="el-icon-plus" @click="handleAdd">新增车辆</el-button>
      </div>

      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item><el-input v-model="query.keyword" placeholder="车牌号" clearable @clear="loadData" /></el-form-item>
        <el-form-item>
          <el-select v-model="query.status" placeholder="状态" clearable @change="loadData">
            <el-option label="空闲" value="IDLE" /><el-option label="运输中" value="RUNNING" /><el-option label="维修中" value="REPAIR" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" icon="el-icon-search" @click="loadData">搜索</el-button></el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="plateNumber" label="车牌号" width="120" />
        <el-table-column prop="type" label="类型" width="80">
          <template slot-scope="{row}">{{ {SMALL:'小型',MEDIUM:'中型',LARGE:'大型'}[row.type] }}</template>
        </el-table-column>
        <el-table-column prop="brand" label="品牌型号" width="120" />
        <el-table-column prop="maxLoad" label="最大载重(吨)" width="110" />
        <el-table-column prop="fuelType" label="燃料类型" width="100">
          <template slot-scope="{row}">
            <span>
              <i :class="row.fuelType==='ELECTRIC'?'el-icon-lightning':row.fuelType==='HYBRID'?'el-icon-refresh':'el-icon-oil'"
                 :style="{color:row.fuelType==='ELECTRIC'?'#27ae60':row.fuelType==='HYBRID'?'#2e86c1':'#e67e22',marginRight:'4px'}"></i>
              {{ {DIESEL:'柴油',GASOLINE:'汽油',ELECTRIC:'电动',HYBRID:'混动'}[row.fuelType] }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="emissionFactor" label="排放因子" width="90" />
        <el-table-column prop="fuelConsumption" label="百公里油耗" width="100" />
        <el-table-column label="所属网点" width="120">
          <template slot-scope="{row}">{{ getStationName(row.stationId) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template slot-scope="{row}">
            <el-tag :type="row.status==='IDLE'?'success':row.status==='RUNNING'?'warning':'danger'" size="small">
              {{ {IDLE:'空闲',RUNNING:'运输中',REPAIR:'维修中'}[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template slot-scope="{row}">
            <el-button type="text" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-popconfirm title="确定删除吗？" @confirm="handleDelete(row.id)">
              <el-button slot="reference" type="text" size="small" style="color:#f56c6c">删除</el-button>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination background layout="total,sizes,prev,pager,next,jumper" :total="total"
        :page-size.sync="query.size" :current-page.sync="query.current"
        :page-sizes="[10,20,50]" @current-change="loadData" @size-change="loadData"
        style="margin-top:16px;text-align:right" />
    </el-card>

    <el-dialog :title="form.id?'编辑车辆':'新增车辆'" :visible.sync="dialogVisible" width="600px">
      <el-form ref="vehicleForm" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="车牌号" prop="plateNumber"><el-input v-model="form.plateNumber" /></el-form-item></el-col>
          <el-col :span="12">
            <el-form-item label="类型" prop="type">
              <el-select v-model="form.type"><el-option label="小型" value="SMALL" /><el-option label="中型" value="MEDIUM" /><el-option label="大型" value="LARGE" /></el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="品牌型号"><el-input v-model="form.brand" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="最大载重(吨)" prop="maxLoad"><el-input-number v-model="form.maxLoad" :min="0" :precision="2" style="width:100%" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="燃料类型" prop="fuelType">
              <el-select v-model="form.fuelType" @change="onFuelTypeChange"><el-option label="柴油" value="DIESEL" /><el-option label="汽油" value="GASOLINE" /><el-option label="电动" value="ELECTRIC" /><el-option label="混动" value="HYBRID" /></el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12"><el-form-item label="排放因子"><el-input-number v-model="form.emissionFactor" :min="0" :precision="4" :step="0.01" style="width:100%" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="百公里油耗"><el-input-number v-model="form.fuelConsumption" :min="0" :precision="2" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12">
            <el-form-item label="所属网点">
              <el-select v-model="form.stationId" placeholder="选择网点" clearable>
                <el-option v-for="s in stations" :key="s.id" :label="s.name" :value="s.id" />
              </el-select>
            </el-form-item>
          </el-col>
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
import { getVehiclePage, addVehicle, updateVehicle, deleteVehicle } from '@/api/vehicle'
import { getStationList } from '@/api/station'

export default {
  name: 'VehicleManagement',
  data() {
    return {
      loading: false, submitting: false, dialogVisible: false,
      query: { current: 1, size: 10, keyword: '', status: '' },
      tableData: [], total: 0, stations: [],
      form: { id: null, plateNumber: '', type: 'MEDIUM', brand: '', maxLoad: 10, fuelType: 'DIESEL', emissionFactor: 2.61, fuelConsumption: 25, stationId: null },
      rules: {
        plateNumber: [{ required: true, message: '请输入车牌号', trigger: 'blur' }],
        type: [{ required: true, message: '请选择类型', trigger: 'change' }],
        maxLoad: [{ required: true, message: '请输入载重', trigger: 'blur' }],
        fuelType: [{ required: true, message: '请选择燃料类型', trigger: 'change' }]
      }
    }
  },
  created() { this.loadData(); this.loadStations() },
  methods: {
    async loadData() {
      this.loading = true
      try { const res = await getVehiclePage(this.query); this.tableData = res.data.records; this.total = res.data.total } finally { this.loading = false }
    },
    async loadStations() { const res = await getStationList(); this.stations = res.data },
    getStationName(id) { const s = this.stations.find(s => s.id === id); return s ? s.name : '-' },
    handleAdd() {
      this.form = { id: null, plateNumber: '', type: 'MEDIUM', brand: '', maxLoad: 10, fuelType: 'DIESEL', emissionFactor: 2.61, fuelConsumption: 25, stationId: null }
      this.dialogVisible = true
    },
    onFuelTypeChange(val) {
      const map = { DIESEL: { ef: 2.61, fc: 25 }, GASOLINE: { ef: 2.30, fc: 20 }, ELECTRIC: { ef: 0.581, fc: 20 }, HYBRID: { ef: 1.50, fc: 15 } }
      if (map[val]) { this.form.emissionFactor = map[val].ef; this.form.fuelConsumption = map[val].fc }
    },
    handleEdit(row) { this.form = { ...row }; this.dialogVisible = true },
    handleSubmit() {
      this.$refs.vehicleForm.validate(async valid => {
        if (!valid) return
        this.submitting = true
        try {
          if (this.form.id) await updateVehicle(this.form)
          else await addVehicle(this.form)
          this.$message.success('操作成功'); this.dialogVisible = false; this.loadData()
        } finally { this.submitting = false }
      })
    },
    async handleDelete(id) { await deleteVehicle(id); this.$message.success('删除成功'); this.loadData() }
  }
}
</script>

<style lang="scss" scoped>
.page-container { .card-header { display:flex; justify-content:space-between; align-items:center; } .search-form { margin-bottom:16px; } }
</style>
