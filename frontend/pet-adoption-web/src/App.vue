<!--
  应用根组件
  提供页面整体布局结构

  @author sunhui
  @since 1.0.0
-->
<template>
  <div id="app">
    <!-- 顶部导航栏 -->
    <Navbar />

    <!-- 路由视图（添加顶部间距避免被导航栏遮挡） -->
    <main class="main-content">
      <router-view />
    </main>

    <!-- 页脚 -->
    <Footer />
  </div>
</template>

<script setup>
import Navbar from '@/components/common/Navbar.vue'
import Footer from '@/components/common/Footer.vue'
</script>

<style>
/* 全局样式在 style.css 中定义 */
</style>
