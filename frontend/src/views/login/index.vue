<template>
  <div class="login-container">
    <div class="login-bg">
      <div class="bg-circle c1"></div>
      <div class="bg-circle c2"></div>
      <div class="bg-circle c3"></div>
    </div>

    <div class="login-card" :class="{ 'card-show': cardVisible }">
      <div class="login-header">
        <div class="logo-icon">
          <i class="el-icon-s-promotion"></i>
        </div>
        <h1>绿色智能物流管理系统</h1>
        <p class="sub-title">Green Intelligent Logistics Management System</p>
        <p class="sub-desc">基于改进Dijkstra算法与碳足迹核算模型</p>
      </div>
      <el-form ref="loginForm" :model="form" :rules="rules" class="login-form">
        <el-form-item prop="username">
          <el-input v-model="form.username" prefix-icon="el-icon-user" placeholder="请输入用户名" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" prefix-icon="el-icon-lock" type="password" placeholder="请输入密码"
            size="large" @keyup.enter.native="handleLogin" show-password />
        </el-form-item>
        <div class="remember-row">
          <el-checkbox v-model="rememberMe">记住用户名</el-checkbox>
        </div>
        <el-button type="primary" :loading="loading" class="login-btn" @click="handleLogin">
          {{ loading ? '登录中...' : '登 录' }}
        </el-button>
      </el-form>
      <div class="login-footer">
        <p style="margin-bottom:8px;font-size:11px;color:#c0c4cc">v1.0.0 | 河北地质大学 毕业设计</p>
        <p>快速登录：
          <el-link type="primary" :underline="false" @click="quickFill('admin','admin123')">管理员</el-link> |
          <el-link type="primary" :underline="false" @click="quickFill('dispatcher1','123456')">调度员</el-link> |
          <el-link type="primary" :underline="false" @click="quickFill('driver1','123456')">司机</el-link>
        </p>
      </div>
    </div>
  </div>
</template>

<script>
import { login } from '@/api/auth'

export default {
  name: 'Login',
  data() {
    return {
      cardVisible: false,
      rememberMe: false,
      form: { username: localStorage.getItem('gl_remember_user') || '', password: '' },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' },
                    { min: 4, message: '密码至少4位', trigger: 'blur' }]
      },
      loading: false
    }
  },
  mounted() {
    setTimeout(() => { this.cardVisible = true }, 100)
    this.rememberMe = !!localStorage.getItem('gl_remember_user')
  },
  methods: {
    quickFill(u, p) {
      this.form.username = u
      this.form.password = p
    },
    handleLogin() {
      this.$refs.loginForm.validate(async valid => {
        if (!valid) return
        this.loading = true
        try {
          const res = await login(this.form)
          if (this.rememberMe) { localStorage.setItem('gl_remember_user', this.form.username) }
          else { localStorage.removeItem('gl_remember_user') }
          this.$store.dispatch('login', { token: res.data.token, user: res.data.user })
          this.$router.push('/')
          this.$message.success('欢迎回来，' + (res.data.user.realName || res.data.user.username))
        } catch (e) {
          // handled by interceptor
        } finally {
          this.loading = false
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.login-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0a1628 0%, #0c2340 30%, #1a5276 60%, #2e86c1 100%);
  position: relative;
  overflow: hidden;
}

.login-bg {
  position: absolute;
  width: 100%;
  height: 100%;
  overflow: hidden;

  .bg-circle {
    position: absolute;
    border-radius: 50%;
    opacity: 0.06;
    background: #4fc3f7;
    animation: floatCircle 20s ease-in-out infinite;
  }

  .c1 { width: 400px; height: 400px; top: -100px; left: -100px; animation-delay: 0s; }
  .c2 { width: 300px; height: 300px; bottom: -80px; right: -50px; animation-delay: 5s; }
  .c3 { width: 200px; height: 200px; top: 40%; left: 60%; animation-delay: 10s; }
}

@keyframes floatCircle {
  0%, 100% { transform: translateY(0) scale(1); }
  50% { transform: translateY(-30px) scale(1.1); }
}

.login-card {
  width: 440px;
  padding: 48px 40px 36px;
  background: rgba(255, 255, 255, 0.96);
  border-radius: 16px;
  box-shadow: 0 24px 80px rgba(0, 0, 0, 0.35);
  z-index: 10;
  transform: translateY(30px);
  opacity: 0;
  transition: all 0.6s cubic-bezier(0.25, 0.46, 0.45, 0.94);

  &.card-show {
    transform: translateY(0);
    opacity: 1;
  }
}

.login-header {
  text-align: center;
  margin-bottom: 36px;

  .logo-icon {
    width: 60px;
    height: 60px;
    margin: 0 auto 16px;
    background: linear-gradient(135deg, #1a5276, #2e86c1);
    border-radius: 14px;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 8px 24px rgba(26, 82, 118, 0.3);

    i {
      font-size: 30px;
      color: #fff;
    }
  }

  h1 {
    font-size: 22px;
    color: #1a5276;
    margin-bottom: 6px;
    letter-spacing: 1px;
  }

  .sub-title {
    font-size: 11px;
    color: #95a5a6;
    text-transform: uppercase;
    letter-spacing: 1px;
    margin-bottom: 4px;
  }

  .sub-desc {
    font-size: 12px;
    color: #7f8c8d;
  }
}

.login-form {
  .el-input {
    height: 44px;
  }
}

.login-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  border-radius: 8px;
  background: linear-gradient(135deg, #1a5276, #2e86c1) !important;
  border: none !important;
  letter-spacing: 4px;
  margin-top: 8px;
  transition: all 0.3s;

  &:hover {
    transform: translateY(-1px);
    box-shadow: 0 6px 20px rgba(46, 134, 193, 0.4);
  }

  &:active {
    transform: translateY(0);
  }
}

.remember-row {
  margin-bottom: 10px;
  .el-checkbox__label { color: #7f8c8d; font-size: 13px; }
}

.login-footer {
  text-align: center;
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;

  p {
    font-size: 12px;
    color: #b0bec5;
  }
}
</style>
