<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2>个人信息</h2>
        <p>查看当前登录账号的基本信息与权限说明。</p>
      </div>
      <el-button :icon="Refresh" :loading="loading" @click="loadProfile">刷新信息</el-button>
    </div>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="8">
        <el-card v-loading="loading" shadow="never" class="content-card profile-summary">
          <div class="avatar-large">{{ avatarText }}</div>
          <h3>{{ user.realName || user.username || '-' }}</h3>
          <p class="username">@{{ user.username || '-' }}</p>
          <el-tag :type="isAdmin ? 'primary' : 'info'" effect="light" round>
            {{ isAdmin ? '管理员' : '普通用户' }}
          </el-tag>
          <div class="permission-note">
            <el-icon><InfoFilled /></el-icon>
            <span v-if="isAdmin">可管理图书、读者，办理借阅与归还，并查看全部借阅记录。</span>
            <span v-else>可查看图书信息以及本人的借阅记录。</span>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="16">
        <el-card v-loading="loading" shadow="never" class="content-card">
          <template #header>
            <span class="title">账号资料</span>
          </template>
          <div class="desc-wrap">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="用户ID">{{ user.id ?? '-' }}</el-descriptions-item>
              <el-descriptions-item label="用户名">{{ user.username || '-' }}</el-descriptions-item>
              <el-descriptions-item label="真实姓名">{{ user.realName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="角色">
                <el-tag :type="isAdmin ? 'primary' : 'info'" effect="light" size="small">
                  {{ isAdmin ? '管理员（ADMIN）' : '普通用户（USER）' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="手机号">{{ user.phone || '-' }}</el-descriptions-item>
              <el-descriptions-item label="创建时间">{{ formatDateTime(user.createTime) }}</el-descriptions-item>
            </el-descriptions>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { InfoFilled, Refresh } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import { formatDateTime } from '@/utils/format'

const authStore = useAuthStore()
const loading = ref(false)

const user = computed(() => authStore.user || {})
const isAdmin = computed(() => authStore.isAdmin)
const avatarText = computed(() => {
  const name = user.value.realName || user.value.username || '用'
  return String(name).slice(0, 1)
})

async function loadProfile() {
  loading.value = true
  try {
    await authStore.fetchUserInfo()
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  } finally {
    loading.value = false
  }
}

onMounted(loadProfile)
</script>

<style scoped>
.profile-summary {
  text-align: center;
  padding: 14px 0 10px;
}

.avatar-large {
  width: 76px;
  height: 76px;
  margin: 4px auto 14px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30px;
  font-weight: 600;
  color: #fff;
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
}

.profile-summary h3 {
  margin: 0 0 6px;
  font-size: 18px;
  font-weight: 600;
  color: #111827;
}

.username {
  margin: 0 0 14px;
  font-size: 13px;
  color: #9ca3af;
}

.permission-note {
  margin: 20px 18px 6px;
  padding: 12px 14px;
  display: flex;
  align-items: flex-start;
  gap: 8px;
  text-align: left;
  font-size: 12px;
  line-height: 1.7;
  color: #4b5563;
  border-radius: 9px;
  background-color: #f5f9ff;
}

.permission-note .el-icon {
  margin-top: 3px;
  flex-shrink: 0;
  color: #2563eb;
}

.desc-wrap {
  padding: 4px 4px 8px;
}

.el-col {
  margin-bottom: 16px;
}
</style>
