<template>
  <div class="page-container">
    <el-card shadow="hover">
      <div slot="header" class="card-header">
        <span><i class="el-icon-office-building" style="margin-right:6px"></i>网点管理</span>
        <el-button type="primary" size="small" icon="el-icon-plus" @click="handleAdd">新增网点</el-button>
      </div>

      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item><el-input v-model="query.keyword" placeholder="网点名称/编号" clearable @clear="loadData" /></el-form-item>
        <el-form-item>
          <el-select v-model="query.type" placeholder="类型" clearable @change="loadData">
            <el-option label="总部" value="HQ" /><el-option label="分部" value="BRANCH" /><el-option label="仓库" value="WAREHOUSE" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" icon="el-icon-search" @click="loadData">搜索</el-button></el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="网点名称" width="150" />
        <el-table-column prop="code" label="编号" width="120" />
        <el-table-column prop="address" label="地址" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="80">
          <template slot-scope="{row}">
            <el-tag size="small" :type="row.type==='HQ'?'danger':row.type==='BRANCH'?'':'warning'" effect="dark">
              <i :class="row.type==='HQ'?'el-icon-s-home':row.type==='WAREHOUSE'?'el-icon-box':'el-icon-office-building'" style="margin-right:2px"></i>
              {{ {HQ:'总部',BRANCH:'分部',WAREHOUSE:'仓库'}[row.type] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="contact" label="联系人" width="100" />
        <el-table-column prop="phone" label="电话" width="130" />
        <el-table-column prop="lng" label="经度" width="100" />
        <el-table-column prop="lat" label="纬度" width="100" />
        <el-table-column prop="status" label="状态" width="80">
          <template slot-scope="{row}">
            <el-tag :type="row.status===1?'success':'info'" size="small">{{ row.status===1?'启用':'停用' }}</el-tag>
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

    <el-dialog :title="form.id?'编辑网点':'新增网点'" :visible.sync="dialogVisible" width="600px">
      <el-form ref="stationForm" :model="form" :rules="rules" label-width="80px">
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="名称" prop="name"><el-input v-model="form.name" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="编号" prop="code"><el-input v-model="form.code" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="地址" prop="address"><el-input v-model="form.address" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="经度"><el-input-number v-model="form.lng" :precision="4" :step="0.01" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="纬度"><el-input-number v-model="form.lat" :precision="4" :step="0.01" style="width:100%" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="联系人"><el-input v-model="form.contact" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="电话"><el-input v-model="form.phone" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="类型" prop="type">
              <el-select v-model="form.type"><el-option label="总部" value="HQ" /><el-option label="分部" value="BRANCH" /><el-option label="仓库" value="WAREHOUSE" /></el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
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
import { getStationPage, addStation, updateStation, deleteStation } from '@/api/station'

export default {
  name: 'StationManagement',
  data() {
    return {
      loading: false, submitting: false, dialogVisible: false,
      query: { current: 1, size: 10, keyword: '', type: '' },
      tableData: [], total: 0,
      form: { id: null, name: '', code: '', address: '', lng: null, lat: null, contact: '', phone: '', type: 'BRANCH', status: 1 },
      rules: {
        name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
        code: [{ required: true, message: '请输入编号', trigger: 'blur' }],
        address: [{ required: true, message: '请输入地址', trigger: 'blur' }],
        type: [{ required: true, message: '请选择类型', trigger: 'change' }]
      }
    }
  },
  created() { this.loadData() },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const res = await getStationPage(this.query)
        this.tableData = res.data.records
        this.total = res.data.total
      } finally { this.loading = false }
    },
    handleAdd() {
      this.form = { id: null, name: '', code: '', address: '', lng: null, lat: null, contact: '', phone: '', type: 'BRANCH', status: 1 }
      this.dialogVisible = true
    },
    handleEdit(row) { this.form = { ...row }; this.dialogVisible = true },
    handleSubmit() {
      this.$refs.stationForm.validate(async valid => {
        if (!valid) return
        this.submitting = true
        try {
          if (this.form.id) await updateStation(this.form)
          else await addStation(this.form)
          this.$message.success('操作成功')
          this.dialogVisible = false
          this.loadData()
        } finally { this.submitting = false }
      })
    },
    async handleDelete(id) { await deleteStation(id); this.$message.success('删除成功'); this.loadData() }
  }
}
</script>

<style lang="scss" scoped>
.page-container { .card-header { display:flex; justify-content:space-between; align-items:center; } .search-form { margin-bottom:16px; } }
</style>
