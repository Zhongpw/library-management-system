<template>
  <div class="app-layout">
    <aside class="sidebar" :class="{ 'is-collapse': isCollapsed }">
      <div class="brand">
        <div class="brand-logo">
          <el-icon :size="22"><Reading /></el-icon>
        </div>
        <div v-if="!isCollapsed" class="brand-text">
          <div class="brand-name">图书管理系统</div>
          <div class="brand-sub">Library Management</div>
        </div>
      </div>

      <el-menu
        :default-active="route.path"
        router
        class="sidebar-menu"
        :collapse="isCollapsed"
        :collapse-transition="false"
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-menu-item index="/books">
          <el-icon><Reading /></el-icon>
          <span>图书管理</span>
        </el-menu-item>
        <el-menu-item v-if="authStore.isAdmin" index="/readers">
          <el-icon><User /></el-icon>
          <span>读者管理</span>
        </el-menu-item>
        <el-menu-item v-if="authStore.isAdmin" index="/borrow">
          <el-icon><Collection /></el-icon>
          <span>借阅管理</span>
        </el-menu-item>
        <el-menu-item index="/records">
          <el-icon><Tickets /></el-icon>
          <span>借阅记录</span>
        </el-menu-item>
        <el-menu-item index="/profile">
          <el-icon><UserFilled /></el-icon>
          <span>个人信息</span>
        </el-menu-item>
      </el-menu>

      <div v-if="!isCollapsed" class="sidebar-footer">课程设计 · Vue 3 + Spring Boot</div>
    </aside>

    <div class="layout-right" :class="{ 'is-collapse': isCollapsed }">
      <header class="topbar">
        <span class="topbar-title">{{ route.meta.title || '首页' }}</span>
        <div class="topbar-right">
          <el-tag :type="authStore.isAdmin ? 'primary' : 'info'" effect="light" round>
            {{ authStore.isAdmin ? '管理员' : '普通用户' }}
          </el-tag>
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-entry">
              <div class="user-avatar">{{ avatarText }}</div>
              <span class="user-name">{{ displayName }}</span>
              <el-icon class="user-arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><UserFilled /></el-icon>
                  个人信息
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowDown,
  Collection,
  HomeFilled,
  Reading,
  SwitchButton,
  Tickets,
  User,
  UserFilled
} from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const displayName = computed(() => authStore.user?.realName || authStore.user?.username || '用户')
const avatarText = computed(() => displayName.value.slice(0, 1))

// 窄屏幕自动收起侧边栏，仅保留图标，避免挤压内容区域
const isCollapsed = ref(false)

function updateCollapse() {
  isCollapsed.value = window.innerWidth <= 992
}

onMounted(() => {
  updateCollapse()
  window.addEventListener('resize', updateCollapse)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', updateCollapse)
})

async function handleCommand(command) {
  if (command === 'profile') {
    router.push('/profile')
    return
  }
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出当前账号吗？', '退出登录', {
        confirmButtonText: '确定退出',
        cancelButtonText: '取消',
        type: 'warning'
      })
    } catch {
      return
    }
    authStore.logout()
    ElMessage.success('已退出登录')
    router.replace('/login')
  }
}
</script>

<style scoped>
.app-layout {
  min-height: 100vh;
  background-color: var(--app-bg);
}

.sidebar {
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  width: 228px;
  z-index: 20;
  display: flex;
  flex-direction: column;
  color: #fff;
  background: linear-gradient(180deg, #0f2a5f 0%, #143f8f 55%, #1d4ed8 100%);
}

.sidebar.is-collapse {
  width: 76px;
}

.sidebar.is-collapse .brand {
  padding: 0;
  justify-content: center;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  height: 64px;
  padding: 0 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.brand-logo {
  width: 38px;
  height: 38px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  background: rgba(255, 255, 255, 0.16);
}

.brand-name {
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.brand-sub {
  margin-top: 2px;
  font-size: 11px;
  letter-spacing: 0.4px;
  color: rgba(255, 255, 255, 0.58);
}

.sidebar-menu {
  flex: 1;
  padding: 12px 10px;
  overflow-y: auto;
  border-right: none;
  background-color: transparent;
  --el-menu-bg-color: transparent;
  --el-menu-text-color: rgba(255, 255, 255, 0.78);
  --el-menu-active-color: #ffffff;
  --el-menu-hover-bg-color: rgba(255, 255, 255, 0.1);
}

.sidebar-menu .el-menu-item {
  height: 46px;
  line-height: 46px;
  margin-bottom: 4px;
  padding-left: 18px !important;
  border-radius: 9px;
}

.sidebar-menu .el-menu-item:hover {
  color: #fff;
  background-color: rgba(255, 255, 255, 0.1);
}

.sidebar-menu .el-menu-item.is-active {
  color: #fff;
  font-weight: 600;
  background-color: rgba(255, 255, 255, 0.18);
}

.sidebar-menu.el-menu--collapse {
  width: 100%;
  padding: 12px 8px;
}

.sidebar-menu.el-menu--collapse .el-menu-item {
  padding: 0 !important;
  justify-content: center;
}

.sidebar-menu.el-menu--collapse .el-menu-item .el-icon {
  margin-right: 0;
}

.sidebar-footer {
  padding: 14px 18px 18px;
  font-size: 11px;
  text-align: center;
  color: rgba(255, 255, 255, 0.45);
}

.layout-right {
  min-height: 100vh;
  margin-left: 228px;
  display: flex;
  flex-direction: column;
}

.layout-right.is-collapse {
  margin-left: 76px;
}

.topbar {
  position: sticky;
  top: 0;
  z-index: 15;
  height: 64px;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: #fff;
  border-bottom: 1px solid var(--app-border);
}

.topbar-title {
  font-size: 16px;
  font-weight: 600;
  color: #111827;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.user-entry {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 6px;
  border-radius: 8px;
  cursor: pointer;
  color: #1f2937;
  outline: none;
}

.user-entry:hover {
  background-color: #f3f6fb;
}

.user-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
}

.user-name {
  font-size: 13px;
}

.user-arrow {
  font-size: 12px;
  color: #9ca3af;
}

.content {
  flex: 1;
  padding: 20px 24px 28px;
}

@media (max-width: 992px) {
  .content {
    padding: 16px;
  }

  .topbar {
    padding: 0 16px;
  }
}

@media (max-width: 640px) {
  .topbar {
    height: 56px;
    padding: 0 12px;
  }

  .topbar-right {
    gap: 8px;
  }

  .topbar-right > .el-tag,
  .user-name {
    display: none;
  }

  .content {
    padding: 12px;
  }
}
</style>
