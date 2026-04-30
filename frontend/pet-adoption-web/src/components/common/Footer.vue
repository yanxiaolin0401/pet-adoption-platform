<!--
  页脚组件
  显示版权信息

  @author sunhui
  @since 1.0.0
-->
<template>
  <footer class="footer">
    <div class="container">
      <div class="footer-content">
        <p>&copy; 2026 宠物救助领养平台. 所有问题权保留.</p>
      </div>
    </div>
  </footer>
</template>

<script setup>
// 页脚组件
</script>

<style scoped>
.footer {
  background: #FFFFFF;
  padding: var(--space-lg) 0;
  margin-top: auto;
  border-top: 1px solid var(--border-color);
}

.footer-content {
  text-align: center;
  color: var(--text-secondary);
  font-size: 14px;
}
</style>
