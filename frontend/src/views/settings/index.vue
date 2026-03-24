<template>
  <div class="page-container">
    <el-card shadow="hover">
      <div slot="header" class="card-header">
        <span><i class="el-icon-setting" style="margin-right:6px"></i>系统配置</span>
      </div>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本设置" name="basic">
          <el-form label-width="120px" style="max-width:600px">
            <el-form-item label="系统名称">
              <el-input v-model="config.systemName" disabled />
            </el-form-item>
            <el-form-item label="版本号">
              <el-input v-model="config.version" disabled />
            </el-form-item>
            <el-form-item label="默认分页大小">
              <el-select v-model="config.pageSize">
                <el-option :value="10" label="10条/页" />
                <el-option :value="20" label="20条/页" />
                <el-option :value="50" label="50条/页" />
              </el-select>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="碳排放参数" name="carbon">
          <el-form label-width="160px" style="max-width:600px">
            <el-form-item label="柴油排放因子(kgCO₂/L)">
              <el-input-number v-model="config.dieselEF" :precision="4" :step="0.01" />
            </el-form-item>
            <el-form-item label="汽油排放因子(kgCO₂/L)">
              <el-input-number v-model="config.gasolineEF" :precision="4" :step="0.01" />
            </el-form-item>
            <el-form-item label="电力排放因子(kgCO₂/kWh)">
              <el-input-number v-model="config.electricEF" :precision="4" :step="0.001" />
            </el-form-item>
            <el-form-item label="载重修正空载系数">
              <el-input-number v-model="config.emptyLoadFactor" :precision="2" :step="0.1" :min="0" :max="1" />
            </el-form-item>
            <el-form-item label="运费重量单价(元/kg)">
              <el-input-number v-model="config.freightRate" :precision="2" :step="0.1" />
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="预警设置" name="warning">
          <el-form label-width="160px" style="max-width:600px">
            <el-form-item label="超时预警阈值(小时)">
              <el-input-number v-model="config.timeoutThreshold" :min="1" />
            </el-form-item>
            <el-form-item label="严重超时阈值(小时)">
              <el-input-number v-model="config.dangerTimeoutThreshold" :min="1" />
            </el-form-item>
            <el-form-item label="预警自动刷新间隔(秒)">
              <el-input-number v-model="config.warningRefreshInterval" :min="10" :max="300" />
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="路径优化" name="route">
          <el-form label-width="160px" style="max-width:600px">
            <el-form-item label="综合最优Alpha值">
              <el-slider v-model="config.balancedAlpha" :min="0" :max="100" :format-tooltip="val => (val/100).toFixed(2)" />
              <p style="color:#909399;font-size:12px;margin-top:4px">
                α={{ (config.balancedAlpha/100).toFixed(2) }}，0=纯费用最低，1=纯距离最短，0.5=综合平衡
              </p>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>

      <div style="margin-top:20px;padding-top:16px;border-top:1px solid #ebeef5">
        <el-button type="primary" icon="el-icon-check" @click="handleSave">保存配置</el-button>
        <el-button icon="el-icon-refresh" @click="handleReset">恢复默认</el-button>
        <span style="color:#909399;font-size:12px;margin-left:16px">配置保存在浏览器本地</span>
      </div>
    </el-card>
  </div>
</template>

<script>
const DEFAULT_CONFIG = {
  systemName: '绿色智能物流管理系统',
  version: 'v1.0.0',
  pageSize: 10,
  dieselEF: 2.61,
  gasolineEF: 2.30,
  electricEF: 0.581,
  emptyLoadFactor: 0.7,
  freightRate: 0.5,
  timeoutThreshold: 24,
  dangerTimeoutThreshold: 48,
  warningRefreshInterval: 30,
  balancedAlpha: 50
}

export default {
  name: 'Settings',
  data() {
    return {
      activeTab: 'basic',
      config: { ...DEFAULT_CONFIG }
    }
  },
  created() {
    const saved = localStorage.getItem('gl_system_config')
    if (saved) {
      try { this.config = { ...DEFAULT_CONFIG, ...JSON.parse(saved) } } catch (e) { /* ignore */ }
    }
  },
  methods: {
    handleSave() {
      localStorage.setItem('gl_system_config', JSON.stringify(this.config))
      this.$message.success('配置已保存')
    },
    handleReset() {
      this.config = { ...DEFAULT_CONFIG }
      localStorage.removeItem('gl_system_config')
      this.$message.success('已恢复默认配置')
    }
  }
}
</script>

<style lang="scss" scoped>
.page-container { .card-header { display:flex; justify-content:space-between; align-items:center; font-weight:bold; color:#1a5276; } }
</style>
