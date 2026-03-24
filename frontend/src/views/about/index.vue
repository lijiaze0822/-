<template>
  <div class="about-page">
    <el-card shadow="hover" class="about-card">
      <div class="about-header">
        <div class="about-logo"><i class="el-icon-s-promotion"></i></div>
        <h1>绿色智能物流管理系统</h1>
        <p class="sub">Green Intelligent Logistics Management System</p>
        <p class="desc">基于改进Dijkstra算法与碳足迹核算模型</p>
      </div>

      <el-divider />

      <el-row :gutter="24">
        <el-col :span="12">
          <h3><i class="el-icon-info" style="color:#2e86c1;margin-right:6px"></i>系统简介</h3>
          <p class="intro-text">
            本系统是面向绿色物流管理领域的智能化平台，核心创新包括：
            改进Dijkstra算法实现距离-路费双权重多目标路径优化、
            基于载重修正的碳足迹精准核算模型、
            以及多角色RBAC权限管理体系。
            系统将智能路径优化、碳排放核算与物流全业务流程深度融合，
            实现绿色物流管理的一体化与智能化。
          </p>
        </el-col>
        <el-col :span="12">
          <h3><i class="el-icon-set-up" style="color:#27ae60;margin-right:6px"></i>技术架构</h3>
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="后端框架">Spring Boot 2.7 + MyBatis Plus 3.5</el-descriptions-item>
            <el-descriptions-item label="安全框架">Spring Security + JWT</el-descriptions-item>
            <el-descriptions-item label="前端框架">Vue.js 2.7 + Element UI 2.15</el-descriptions-item>
            <el-descriptions-item label="数据可视化">ECharts 5.5</el-descriptions-item>
            <el-descriptions-item label="数据库">MySQL 8.0</el-descriptions-item>
            <el-descriptions-item label="缓存">Caffeine</el-descriptions-item>
            <el-descriptions-item label="运行环境">JDK 17 + Node.js 18+</el-descriptions-item>
          </el-descriptions>
        </el-col>
      </el-row>

      <el-divider />

      <h3><i class="el-icon-menu" style="color:#f39c12;margin-right:6px"></i>功能模块</h3>
      <el-row :gutter="16">
        <el-col :span="8" v-for="m in modules" :key="m.title">
          <div class="module-card" :style="{borderLeftColor: m.color}">
            <i :class="m.icon" :style="{color: m.color}"></i>
            <div>
              <b>{{ m.title }}</b>
              <p>{{ m.desc }}</p>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-divider />

      <el-row :gutter="24">
        <el-col :span="12">
          <h3><i class="el-icon-cpu" style="color:#e74c3c;margin-right:6px"></i>核心算法</h3>
          <div class="algo-box">
            <p><b>改进Dijkstra算法</b></p>
            <p class="formula">综合权重 = α × (距离/最大距离) + (1-α) × (路费/最大路费)</p>
            <ul>
              <li>α = 1.0 → 距离最短模式</li>
              <li>α = 0.0 → 费用最低模式</li>
              <li>α = 0.5 → 综合最优模式</li>
            </ul>
          </div>
        </el-col>
        <el-col :span="12">
          <h3><i class="el-icon-sunny" style="color:#27ae60;margin-right:6px"></i>碳核算模型</h3>
          <div class="algo-box">
            <p><b>碳足迹核算公式</b></p>
            <p class="formula">CO₂(kg) = 距离(km) × 油耗(L/100km) / 100 × EF(kgCO₂/L) × 载重修正</p>
            <ul>
              <li>载重修正 = 0.7 + 0.3 × (实际载重/最大载重)</li>
              <li>柴油EF = 2.61，汽油EF = 2.30，电力EF = 0.581</li>
            </ul>
          </div>
        </el-col>
      </el-row>

      <el-divider />

      <h3><i class="el-icon-s-tools" style="color:#2e86c1;margin-right:6px"></i>开发工具</h3>
      <div style="display:flex;gap:12px;flex-wrap:wrap">
        <el-button type="primary" size="small" icon="el-icon-plus" @click="generateTestData(10)" :loading="generating">
          生成10条测试订单
        </el-button>
        <el-button type="warning" size="small" icon="el-icon-plus" @click="generateTestData(50)" :loading="generating">
          生成50条测试订单
        </el-button>
        <el-button type="danger" size="small" icon="el-icon-plus" @click="generateTestData(100)" :loading="generating">
          生成100条测试订单
        </el-button>
      </div>

      <div class="about-footer">
        <p>版本 v1.0.0 | 河北地质大学 本科毕业设计</p>
      </div>
    </el-card>
  </div>
</template>

<script>
import request from '@/utils/request'

export default {
  name: 'About',
  data() {
    return {
      generating: false,
      modules: [
        { title: '基础档案与权限管理', desc: 'RBAC三角色权限，网点/车辆/司机管理', icon: 'el-icon-user-solid', color: '#2e86c1' },
        { title: '智能订单生命周期管理', desc: '订单全流程状态流转与追踪', icon: 'el-icon-document', color: '#27ae60' },
        { title: '智能路径优化', desc: '改进Dijkstra多目标路径规划', icon: 'el-icon-map-location', color: '#f39c12' },
        { title: '碳足迹追踪核算', desc: 'CO₂排放计算与减排对比', icon: 'el-icon-sunny', color: '#e74c3c' },
        { title: '运营数据分析看板', desc: 'ECharts多维度数据可视化', icon: 'el-icon-data-analysis', color: '#8e44ad' },
        { title: '异常预警与库存联动', desc: '超时/超重/库存不足预警', icon: 'el-icon-warning', color: '#e67e22' }
      ]
    }
  },
  methods: {
    async generateTestData(count) {
      this.generating = true
      try {
        const res = await request.post(`/test-data/generate-orders?count=${count}`)
        this.$message.success(`成功生成 ${res.data} 条测试订单`)
      } catch (e) {
        this.$message.error('生成失败，请确认已登录管理员账号')
      } finally {
        this.generating = false
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.about-page { max-width: 1000px; margin: 0 auto; }

.about-card { border-radius: 16px; border: none; padding: 20px; }

.about-header {
  text-align: center; margin-bottom: 20px;
  .about-logo {
    width: 72px; height: 72px; margin: 0 auto 16px;
    background: linear-gradient(135deg, #1a5276, #2e86c1); border-radius: 18px;
    display: flex; align-items: center; justify-content: center;
    box-shadow: 0 8px 24px rgba(26,82,118,0.3);
    i { font-size: 36px; color: #fff; }
  }
  h1 { color: #1a5276; font-size: 24px; }
  .sub { color: #7f8c8d; font-size: 12px; letter-spacing: 2px; margin: 4px 0; }
  .desc { color: #909399; font-size: 13px; }
}

.intro-text { color: #606266; line-height: 1.8; font-size: 14px; text-indent: 2em; }

.module-card {
  display: flex; align-items: flex-start; gap: 12px;
  padding: 14px; margin-bottom: 12px; border-radius: 8px;
  background: #fafbfc; border-left: 3px solid;
  i { font-size: 24px; margin-top: 2px; }
  b { font-size: 14px; color: #303133; }
  p { font-size: 12px; color: #909399; margin-top: 2px; }
}

.algo-box {
  background: #f5f7fa; border-radius: 8px; padding: 16px;
  .formula { font-family: 'Consolas', monospace; color: #1a5276; font-size: 13px; margin: 8px 0; background: #fff; padding: 8px 12px; border-radius: 4px; border: 1px solid #ebeef5; }
  ul { margin: 8px 0 0 20px; li { color: #606266; font-size: 13px; margin: 4px 0; } }
}

.about-footer { text-align: center; margin-top: 24px; color: #c0c4cc; font-size: 12px; }
</style>
