<template>
  <div class="admin-layout">
    <!-- 侧边栏 -->
    <aside class="admin-sidebar">
      <div class="sidebar-header">
        <div class="logo-icon">IM</div>
        <span class="logo-text">管理后台</span>
      </div>

      <nav class="sidebar-nav">
        <div class="nav-section">
          <router-link to="/" class="nav-item" :class="{ active: route.path === '/' }">
            <el-icon><DataBoard /></el-icon>
            <span>仪表盘</span>
          </router-link>
        </div>

        <div class="nav-section">
          <div class="nav-title">用户与群组</div>
          <router-link to="/users" class="nav-item" :class="{ active: route.path === '/users' }">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </router-link>
          <router-link to="/groups" class="nav-item" :class="{ active: route.path === '/groups' }">
            <el-icon><ChatDotRound /></el-icon>
            <span>群组管理</span>
          </router-link>
          <router-link to="/messages" class="nav-item" :class="{ active: route.path === '/messages' }">
            <el-icon><Message /></el-icon>
            <span>消息审计</span>
          </router-link>
        </div>

        <div class="nav-section">
          <div class="nav-title">开放平台</div>
          <router-link to="/clients" class="nav-item" :class="{ active: route.path === '/clients' }">
            <el-icon><Connection /></el-icon>
            <span>接入方管理</span>
          </router-link>
          <router-link to="/api-logs" class="nav-item" :class="{ active: route.path === '/api-logs' }">
            <el-icon><Document /></el-icon>
            <span>API 日志</span>
          </router-link>
          <router-link to="/webhooks" class="nav-item" :class="{ active: route.path === '/webhooks' }">
            <el-icon><Link /></el-icon>
            <span>Webhook</span>
          </router-link>
          <router-link to="/tokens" class="nav-item" :class="{ active: route.path === '/tokens' }">
            <el-icon><Key /></el-icon>
            <span>授权管理</span>
          </router-link>
          <router-link to="/api-docs" class="nav-item" :class="{ active: route.path === '/api-docs' }">
            <el-icon><Notebook /></el-icon>
            <span>API 文档</span>
          </router-link>
        </div>

        <div class="nav-section">
          <div class="nav-title">内容安全</div>
          <router-link to="/sensitive-words" class="nav-item" :class="{ active: route.path === '/sensitive-words' }">
            <el-icon><Warning /></el-icon>
            <span>敏感词</span>
          </router-link>
          <router-link to="/files" class="nav-item" :class="{ active: route.path === '/files' }">
            <el-icon><Folder /></el-icon>
            <span>文件管理</span>
          </router-link>
        </div>

        <div class="nav-section">
          <div class="nav-title">系统设置</div>
          <router-link to="/config" class="nav-item" :class="{ active: route.path === '/config' }">
            <el-icon><Setting /></el-icon>
            <span>系统配置</span>
          </router-link>
          <router-link to="/audit-logs" class="nav-item" :class="{ active: route.path === '/audit-logs' }">
            <el-icon><List /></el-icon>
            <span>操作日志</span>
          </router-link>
          <router-link to="/admins" class="nav-item" :class="{ active: route.path === '/admins' }">
            <el-icon><UserFilled /></el-icon>
            <span>管理员</span>
          </router-link>
        </div>
      </nav>
    </aside>

    <!-- 主内容区 -->
    <div class="admin-main">
      <!-- 头部 -->
      <header class="admin-header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="route.meta.title">
              {{ route.meta.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32">Admin</el-avatar>
              <span class="username">管理员</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <!-- 内容区 -->
      <main class="admin-content">
        <router-view v-slot="{ Component }">
          <keep-alive :max="10">
            <component :is="Component" />
          </keep-alive>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'
import {
  DataBoard,
  User,
  UserFilled,
  ChatDotRound,
  Message,
  Connection,
  Setting,
  ArrowDown,
  Document,
  Link,
  Key,
  Warning,
  Folder,
  List,
  Notebook,
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const handleCommand = (command: string) => {
  if (command === 'logout') {
    localStorage.removeItem('admin_token')
    router.push('/login')
  }
}
</script>

<style scoped>
.sidebar-header {
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  gap: 12px;
}

.logo-icon {
  width: 36px;
  height: 36px;
  background: #2563eb;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 700;
  font-size: 14px;
  letter-spacing: -1px;
}

.logo-text {
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.sidebar-nav {
  padding: 8px 12px;
  overflow-y: auto;
  flex: 1;
}

.nav-section {
  margin-bottom: 8px;
}

.nav-title {
  padding: 16px 12px 8px;
  font-size: 12px;
  font-weight: 600;
  color: #6b7280;
  letter-spacing: 0.5px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 11px 12px;
  border-radius: 8px;
  color: #e5e7eb;
  text-decoration: none;
  font-size: 14px;
  transition: all 0.15s ease;
  margin-bottom: 2px;
}

.nav-item:hover {
  background: #3b4a5a;
  color: #fff;
}

.nav-item.active {
  background: #2563eb;
  color: #fff;
  font-weight: 500;
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.3);
}

.nav-item .el-icon {
  font-size: 18px;
}

.nav-item.active .el-icon {
  color: #fff;
}

.header-left {
  flex: 1;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 8px;
  transition: background 0.2s;
}

.user-info:hover {
  background: #f5f5f5;
}

.username {
  margin: 0 8px;
  color: #374151;
  font-weight: 500;
}
</style>
