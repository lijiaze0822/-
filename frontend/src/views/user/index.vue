<template>
  <div class="page-container">
    <el-card shadow="hover">
      <div slot="header" class="card-header">
        <span><i class="el-icon-user-solid" style="margin-right:6px"></i>用户管理</span>
        <el-button type="primary" size="small" icon="el-icon-plus" @click="handleAdd">新增用户</el-button>
      </div>

      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item><el-input v-model="query.keyword" placeholder="用户名/姓名" clearable @clear="loadData" /></el-form-item>
        <el-form-item>
          <el-select v-model="query.role" placeholder="角色" clearable @change="loadData">
            <el-option label="管理员" value="ADMIN" /><el-option label="调度员" value="DISPATCHER" /><el-option label="司机" value="DRIVER" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" icon="el-icon-search" @click="loadData">搜索</el-button></el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" stripe border style="width:100%">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column prop="role" label="角色" width="100">
          <template slot-scope="{row}">
            <el-tag :type="row.role==='ADMIN'?'danger':row.role==='DISPATCHER'?'warning':'info'" size="small">
              {{ {ADMIN:'管理员',DISPATCHER:'调度员',DRIVER:'司机'}[row.role] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template slot-scope="{row}">
            <span style="display:inline-flex;align-items:center;gap:4px">
              <span :style="{width:'8px',height:'8px',borderRadius:'50%',background:row.status===1?'#27ae60':'#c0c4cc',display:'inline-block'}"></span>
              {{ row.status===1?'启用':'禁用' }}
            </span>
          </template>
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

    <el-dialog :title="form.id ? '编辑用户' : '新增用户'" :visible.sync="dialogVisible" width="500px" @close="resetForm">
      <el-form ref="userForm" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="用户名" prop="username"><el-input v-model="form.username" :disabled="!!form.id" /></el-form-item>
        <el-form-item label="密码" :prop="form.id?'':'password'"><el-input v-model="form.password" type="password" :placeholder="form.id?'不修改请留空':''" show-password /></el-form-item>
        <el-form-item label="真实姓名" prop="realName"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role"><el-option label="管理员" value="ADMIN" /><el-option label="调度员" value="DISPATCHER" /><el-option label="司机" value="DRIVER" /></el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getUserPage, addUser, updateUser, deleteUser } from '@/api/user'

export default {
  name: 'UserManagement',
  data() {
    return {
      loading: false, submitting: false, dialogVisible: false,
      query: { current: 1, size: 10, keyword: '', role: '' },
      tableData: [], total: 0,
      form: { id: null, username: '', password: '', realName: '', phone: '', email: '', role: 'DISPATCHER', status: 1 },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
        realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        role: [{ required: true, message: '请选择角色', trigger: 'change' }]
      }
    }
  },
  created() { this.loadData() },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const res = await getUserPage(this.query)
        this.tableData = res.data.records
        this.total = res.data.total
      } finally { this.loading = false }
    },
    handleAdd() {
      this.form = { id: null, username: '', password: '', realName: '', phone: '', email: '', role: 'DISPATCHER', status: 1 }
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.form = { ...row, password: '' }
      this.dialogVisible = true
    },
    handleSubmit() {
      this.$refs.userForm.validate(async valid => {
        if (!valid) return
        this.submitting = true
        try {
          if (this.form.id) { await updateUser(this.form) }
          else { await addUser(this.form) }
          this.$message.success('操作成功')
          this.dialogVisible = false
          this.loadData()
        } finally { this.submitting = false }
      })
    },
    async handleDelete(id) {
      await deleteUser(id)
      this.$message.success('删除成功')
      this.loadData()
    },
    resetForm() { this.$refs.userForm && this.$refs.userForm.resetFields() }
  }
}
</script>

<style lang="scss" scoped>
.page-container { .card-header { display:flex; justify-content:space-between; align-items:center; } .search-form { margin-bottom:16px; } }
</style>
