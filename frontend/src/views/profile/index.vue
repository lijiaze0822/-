<template>
  <div class="profile-page">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card shadow="hover" class="profile-card">
          <div class="profile-avatar">
            <el-avatar :size="80" icon="el-icon-user-solid" style="background:linear-gradient(135deg,#1a5276,#2e86c1)" />
            <h3>{{ userInfo.realName || userInfo.username }}</h3>
            <el-tag :type="roleType" size="small" effect="dark">{{ roleLabel }}</el-tag>
          </div>
          <el-descriptions :column="1" border size="small" style="margin-top:20px">
            <el-descriptions-item label="用户名">{{ userInfo.username }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ userInfo.phone || '-' }}</el-descriptions-item>
            <el-descriptions-item label="角色">{{ roleLabel }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card shadow="hover">
          <div slot="header"><b><i class="el-icon-edit" style="margin-right:6px"></i>修改信息</b></div>
          <el-form ref="profileForm" :model="form" :rules="rules" label-width="80px" style="max-width:500px">
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="form.realName" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="form.email" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="handleSave">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card shadow="hover" style="margin-top:16px">
          <div slot="header"><b><i class="el-icon-lock" style="margin-right:6px"></i>修改密码</b></div>
          <el-form ref="pwdForm" :model="pwdForm" :rules="pwdRules" label-width="80px" style="max-width:500px">
            <el-form-item label="新密码" prop="password">
              <el-input v-model="pwdForm.password" type="password" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="warning" :loading="changingPwd" @click="handleChangePwd">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import request from '@/utils/request'

export default {
  name: 'Profile',
  data() {
    return {
      saving: false,
      changingPwd: false,
      form: { realName: '', phone: '', email: '' },
      pwdForm: { password: '', confirmPassword: '' },
      rules: {
        realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        phone: [{ pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }]
      },
      pwdRules: {
        password: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 4, message: '密码至少4位', trigger: 'blur' }],
        confirmPassword: [{ required: true, message: '请确认密码', trigger: 'blur' },
          { validator: (rule, value, cb) => value === this.pwdForm.password ? cb() : cb(new Error('两次密码不一致')), trigger: 'blur' }]
      }
    }
  },
  computed: {
    userInfo() { return this.$store.getters.userInfo },
    roleLabel() { return { ADMIN: '管理员', DISPATCHER: '调度员', DRIVER: '司机' }[this.userInfo.role] || '用户' },
    roleType() { return { ADMIN: 'danger', DISPATCHER: 'warning', DRIVER: 'info' }[this.userInfo.role] || 'info' }
  },
  created() {
    this.form.realName = this.userInfo.realName || ''
    this.form.phone = this.userInfo.phone || ''
    this.form.email = this.userInfo.email || ''
  },
  methods: {
    async handleSave() {
      this.$refs.profileForm.validate(async valid => {
        if (!valid) return
        this.saving = true
        try {
          await request.put('/user', { id: this.userInfo.id, ...this.form })
          this.$store.commit('SET_USER_INFO', { ...this.userInfo, ...this.form })
          this.$message.success('信息修改成功')
        } finally { this.saving = false }
      })
    },
    async handleChangePwd() {
      this.$refs.pwdForm.validate(async valid => {
        if (!valid) return
        this.changingPwd = true
        try {
          await request.put('/user', { id: this.userInfo.id, password: this.pwdForm.password })
          this.$message.success('密码修改成功，请重新登录')
          this.$store.dispatch('logout')
          this.$router.push('/login')
        } finally { this.changingPwd = false }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.profile-card {
  border-radius: 12px;
  .profile-avatar {
    text-align: center;
    padding: 20px 0;
    h3 { margin: 12px 0 6px; color: #303133; }
  }
}
</style>
