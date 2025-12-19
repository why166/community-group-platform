<template>
  <router-view />
</template>

<script setup>
/**
 * 根组件
 * 作为应用的入口组件，包含路由视图
 */
</script>

<style>
/* 全局样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  height: 100%;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
  background-color: #f0f2f5;
}

/* 防止页面切换时白屏 */
.layout-content > * {
  min-height: 100%;
  background-color: transparent;
}

/* 路由视图容器 */
.router-view-container {
  min-height: calc(100vh - 64px - 40px);
}
</style>
