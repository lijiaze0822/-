<template>
  <div class="error-page">
    <div class="error-content">
      <div class="error-code">404</div>
      <h2>页面未找到</h2>
      <p>抱歉，您访问的页面不存在或已被移除</p>
      <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
      <el-button @click="$router.back()">返回上页</el-button>
    </div>
  </div>
</template>

<script>
export default { name: 'NotFound' }
</script>

<style lang="scss" scoped>
.error-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;

  .error-content {
    text-align: center;

    .error-code {
      font-size: 120px;
      font-weight: 900;
      color: #2e86c1;
      line-height: 1;
      margin-bottom: 10px;
      background: linear-gradient(135deg, #1a5276, #4fc3f7);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }

    h2 { color: #303133; font-size: 24px; margin-bottom: 10px; }
    p { color: #909399; margin-bottom: 24px; }
  }
}
</style>
