<template>
  <el-container class="app-container">
    <el-aside width="220px" class="sidebar">
      <div class="logo">
        <el-icon size="28"><EditPen /></el-icon>
        <span>文章管理后台</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#ffd04b">
        <el-menu-item index="/articles">
          <el-icon><Document /></el-icon>
          <span>文章管理</span>
        </el-menu-item>
        <el-menu-item index="/categories">
          <el-icon><Collection /></el-icon>
          <span>分类管理</span>
        </el-menu-item>
        <el-menu-item index="/tags">
          <el-icon><PriceTag /></el-icon>
          <span>标签管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span class="title">{{ pageTitle }}</span>
      </el-header>
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/articles')) return '/articles'
  if (path.startsWith('/categories')) return '/categories'
  if (path.startsWith('/tags')) return '/tags'
  return '/articles'
})

const pageTitle = computed(() => {
  const path = route.path
  if (path === '/articles' || path === '/') return '文章列表'
  if (path === '/articles/new') return '新建文章'
  if (path.startsWith('/articles/edit')) return '编辑文章'
  if (path === '/categories') return '分类管理'
  if (path === '/tags') return '标签管理'
  return '文章管理后台'
})
</script>

<style scoped>
.app-container {
  height: 100vh;
}
.sidebar {
  background-color: #304156;
  overflow: hidden;
}
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  background-color: #2b2f3a;
}
.el-menu {
  border-right: none;
}
.header {
  background-color: #fff;
  display: flex;
  align-items: center;
  border-bottom: 1px solid #e4e7ed;
}
.title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}
.main-content {
  background-color: #f0f2f5;
  padding: 20px;
}
</style>
