<template>
  <el-container class="layout-container">
    <el-aside :width="sidebarCollapse ? '64px' : '220px'" class="sidebar">
      <div class="logo">
        <div class="logo-icon"><i class="el-icon-s-promotion"></i></div>
        <transition name="fade-text">
          <span v-show="!sidebarCollapse" class="logo-text">绿色物流</span>
        </transition>
      </div>
      <el-menu
        :default-active="$route.path"
        :collapse="sidebarCollapse"
        background-color="#0c2340"
        text-color="#8fa8c8"
        active-text-color="#4fc3f7"
        router
        unique-opened
      >
        <template v-for="item in menuItems">
          <el-menu-item :key="item.path" :index="item.path" v-if="!item.hidden && hasPermission(item)" class="menu-item-custom">
            <i :class="item.icon"></i>
            <span slot="title">{{ item.title }}</span>
          </el-menu-item>
        </template>
      </el-menu>

      <div class="sidebar-footer" v-show="!sidebarCollapse">
        <div class="version-info">v1.0.0</div>
      </div>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <i :class="sidebarCollapse ? 'el-icon-s-unfold' : 'el-icon-s-fold'" class="collapse-btn"
            @click="$store.commit('TOGGLE_SIDEBAR')" />
          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-input v-model="searchKeyword" placeholder="搜索订单号..." prefix-icon="el-icon-search" size="small"
            style="width:200px;margin-right:12px" clearable @keyup.enter.native="handleGlobalSearch" />
          <el-badge :value="warningCount" :max="99" :hidden="warningCount===0" class="warning-badge">
            <el-button icon="el-icon-bell" circle size="small" @click="$router.push('/warning')" />
          </el-badge>
          <el-dropdown @command="handleCommand" trigger="click">
            <div class="user-avatar-wrap">
              <el-avatar :size="32" icon="el-icon-user-solid" style="background:#2e86c1" />
              <span class="user-name">{{ userInfo.realName || userInfo.username || '用户' }}</span>
              <i class="el-icon-arrow-down"></i>
            </div>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item icon="el-icon-user" disabled>
                <span>{{ {ADMIN:'管理员',DISPATCHER:'调度员',DRIVER:'司机'}[userInfo.role] || '用户' }}</span>
              </el-dropdown-item>
              <el-dropdown-item divided icon="el-icon-key" command="password">修改密码</el-dropdown-item>
              <el-dropdown-item icon="el-icon-switch-button" command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main-content" ref="mainContent">
        <transition name="fade-transform" mode="out-in">
          <keep-alive :include="cachedViews">
            <router-view :key="$route.path" />
          </keep-alive>
        </transition>
        <el-backtop target=".main-content" :bottom="40" :right="40" />
      </el-main>
    </el-container>

    <!-- 修改密码 -->
    <el-dialog title="修改密码" :visible.sync="pwdDialogVisible" width="400px" append-to-body>
      <el-form ref="pwdForm" :model="pwdForm" :rules="pwdRules" label-width="80px">
        <el-form-item label="新密码" prop="password">
          <el-input v-model="pwdForm.password" type="password" show-password placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="pwdDialogVisible=false">取消</el-button>
        <el-button type="primary" @click="handleChangePwd">确定</el-button>
      </div>
    </el-dialog>
  </el-container>
</template>

<script>
import request from '@/utils/request'

export default {
  name: 'Layout',
  data() {
    return {
      cachedViews: ['Dashboard', 'OrderManagement', 'StationManagement', 'VehicleManagement', 'DriverManagement'],
      warningCount: 0,
      searchKeyword: '',
      pwdDialogVisible: false,
      pwdForm: { password: '', confirmPassword: '' },
      pwdRules: {
        password: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 4, message: '密码至少4位', trigger: 'blur' }],
        confirmPassword: [{ required: true, message: '请确认密码', trigger: 'blur' },
          { validator: (rule, value, cb) => value === this.pwdForm.password ? cb() : cb(new Error('两次密码不一致')), trigger: 'blur' }]
      }
    }
  },
  computed: {
    sidebarCollapse() { return this.$store.getters.sidebarCollapse },
    userInfo() { return this.$store.getters.userInfo },
    menuItems() {
      const routes = this.$router.options.routes
      const main = routes.find(r => r.path === '/')
      if (!main) return []
      return main.children
        .filter(c => !c.meta?.hidden)
        .map(c => ({ path: '/' + c.path, title: c.meta?.title || c.name, icon: c.meta?.icon || 'el-icon-menu', roles: c.meta?.roles, hidden: c.meta?.hidden }))
    }
  },
  created() { this.loadWarningCount() },
  methods: {
    hasPermission(item) {
      if (!item.roles || item.roles.length === 0) return true
      return item.roles.includes(this.userInfo.role)
    },
    handleCommand(cmd) {
      if (cmd === 'logout') {
        this.$store.dispatch('logout')
        this.$router.push('/login')
        this.$message.success('已退出登录')
      } else if (cmd === 'password') {
        this.pwdForm = { password: '', confirmPassword: '' }
        this.pwdDialogVisible = true
      }
    },
    handleGlobalSearch() {
      if (this.searchKeyword.trim()) {
        this.$router.push({ path: '/order', query: { keyword: this.searchKeyword.trim() } })
        this.searchKeyword = ''
      }
    },
    async loadWarningCount() {
      try {
        const res = await request.get('/warning/page', { params: { current: 1, size: 1, handled: 0 } })
        this.warningCount = res.data.total || 0
      } catch (e) { /* ignore */ }
    },
    handleChangePwd() {
      this.$refs.pwdForm.validate(async valid => {
        if (!valid) return
        try {
          const userId = this.userInfo.id
          await request.put('/user', { id: userId, password: this.pwdForm.password })
          this.$message.success('密码修改成功，请重新登录')
          this.pwdDialogVisible = false
          this.$store.dispatch('logout')
          this.$router.push('/login')
        } catch (e) { /* handled */ }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.layout-container { height: 100vh; }

.sidebar {
  background: linear-gradient(180deg, #0c2340 0%, #0a1b30 100%);
  transition: width 0.3s cubic-bezier(0.25, 0.46, 0.45, 0.94);
  overflow: hidden;
  display: flex;
  flex-direction: column;

  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-bottom: 1px solid rgba(255, 255, 255, 0.06);
    padding: 0 16px;

    .logo-icon {
      width: 36px; height: 36px;
      background: linear-gradient(135deg, #2e86c1, #4fc3f7);
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;

      i { font-size: 20px; color: #fff; }
    }

    .logo-text {
      color: #4fc3f7;
      font-size: 16px;
      font-weight: bold;
      margin-left: 10px;
      white-space: nowrap;
    }
  }

  .el-menu {
    border-right: none;
    flex: 1;
  }

  .menu-item-custom {
    margin: 2px 8px;
    border-radius: 8px;
    transition: all 0.3s;

    &:hover {
      background: rgba(79, 195, 247, 0.08) !important;
    }

    &.is-active {
      background: rgba(79, 195, 247, 0.15) !important;
      color: #4fc3f7 !important;
      font-weight: 600;
    }
  }

  .sidebar-footer {
    padding: 12px 16px;
    border-top: 1px solid rgba(255, 255, 255, 0.06);
    text-align: center;

    .version-info { color: rgba(255, 255, 255, 0.2); font-size: 11px; }
  }
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);
  padding: 0 24px;
  z-index: 100;

  .header-left {
    display: flex;
    align-items: center;
    gap: 16px;

    .collapse-btn {
      font-size: 20px;
      cursor: pointer;
      color: #606266;
      transition: color 0.3s;
      &:hover { color: #2e86c1; }
    }
  }

  .header-right {
    display: flex;
    align-items: center;
    gap: 16px;

    .warning-badge {
      cursor: pointer;
    }

    .user-avatar-wrap {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      padding: 4px 8px;
      border-radius: 8px;
      transition: background 0.3s;

      &:hover { background: #f5f7fa; }

      .user-name { font-size: 14px; color: #303133; }
      .el-icon-arrow-down { font-size: 12px; color: #909399; }
    }
  }
}

.main-content {
  background: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}

.fade-text-enter-active, .fade-text-leave-active { transition: opacity 0.2s; }
.fade-text-enter, .fade-text-leave-to { opacity: 0; }

.fade-transform-enter-active, .fade-transform-leave-active {
  transition: all 0.25s ease;
}
.fade-transform-enter {
  opacity: 0;
  transform: translateX(10px);
}
.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(-10px);
}
</style>
