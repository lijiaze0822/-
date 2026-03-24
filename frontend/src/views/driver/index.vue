<template>
  <div class="page-container">
    <el-card shadow="hover">
      <div slot="header" class="card-header">
        <span>司机管理</span>
        <el-button type="primary" size="small" icon="el-icon-plus" @click="handleAdd">新增司机</el-button>
      </div>

      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item><el-input v-model="query.keyword" placeholder="姓名/手机号" clearable @clear="loadData" /></el-form-item>
        <el-form-item>
          <el-select v-model="query.status" placeholder="状态" clearable @change="loadData">
            <el-option label="空闲" value="FREE" /><el-option label="运输中" value="BUSY" /><el-option label="休息" value="OFF" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" icon="el-icon-search" @click="loadData">搜索</el-button></el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="姓名" width="120">
          <template slot-scope="{row}">
            <div style="display:flex;align-items:center;gap:8px">
              <el-avatar :size="28" icon="el-icon-user" style="background:#2e86c1;flex-shrink:0" />
              <span>{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="licenseNumber" label="驾驶证号" width="140" />
        <el-table-column prop="licenseType" label="准驾车型" width="90" />
        <el-table-column prop="status" label="状态" width="90">
          <template slot-scope="{row}">
            <el-tag :type="row.status==='FREE'?'success':row.status==='BUSY'?'warning':'info'" size="small">
              {{ {FREE:'空闲',BUSY:'运输中',OFF:'休息'}[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="所属网点" width="120">
          <template slot-scope="{row}">{{ getStationName(row.stationId) }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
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

    <el-dialog :title="form.id?'编辑司机':'新增司机'" :visible.sync="dialogVisible" width="550px">
      <el-form ref="driverForm" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="姓名" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="手机号" prop="phone"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="身份证号"><el-input v-model="form.idCard" /></el-form-item>
        <el-form-item label="驾驶证号"><el-input v-model="form.licenseNumber" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="准驾车型">
              <el-select v-model="form.licenseType"><el-option label="B2" value="B2" /><el-option label="A2" value="A2" /><el-option label="C1" value="C1" /></el-select>
            </el-form-item>
          </el-col>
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
import { getDriverPage, addDriver, updateDriver, deleteDriver } from '@/api/driver'
import { getStationList } from '@/api/station'

export default {
  name: 'DriverManagement',
  data() {
    return {
      loading: false, submitting: false, dialogVisible: false,
      query: { current: 1, size: 10, keyword: '', status: '' },
      tableData: [], total: 0, stations: [],
      form: { id: null, name: '', phone: '', idCard: '', licenseNumber: '', licenseType: 'B2', stationId: null },
      rules: {
        name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
      }
    }
  },
  created() { this.loadData(); this.loadStations() },
  methods: {
    async loadData() {
      this.loading = true
      try { const res = await getDriverPage(this.query); this.tableData = res.data.records; this.total = res.data.total } finally { this.loading = false }
    },
    async loadStations() { const res = await getStationList(); this.stations = res.data },
    getStationName(id) { const s = this.stations.find(s => s.id === id); return s ? s.name : '-' },
    handleAdd() { this.form = { id: null, name: '', phone: '', idCard: '', licenseNumber: '', licenseType: 'B2', stationId: null }; this.dialogVisible = true },
    handleEdit(row) { this.form = { ...row }; this.dialogVisible = true },
    handleSubmit() {
      this.$refs.driverForm.validate(async valid => {
        if (!valid) return
        this.submitting = true
        try {
          if (this.form.id) await updateDriver(this.form)
          else await addDriver(this.form)
          this.$message.success('操作成功'); this.dialogVisible = false; this.loadData()
        } finally { this.submitting = false }
      })
    },
    async handleDelete(id) { await deleteDriver(id); this.$message.success('删除成功'); this.loadData() }
  }
}
</script>

<style lang="scss" scoped>
.page-container { .card-header { display:flex; justify-content:space-between; align-items:center; } .search-form { margin-bottom:16px; } }
</style>
