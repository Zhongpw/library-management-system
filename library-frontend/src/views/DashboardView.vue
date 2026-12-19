<template>
  <div class="page-container dashboard">
    <div class="welcome-card">
      <div>
        <h2>{{ greeting }}，{{ displayName }}</h2>
        <p>
          {{ isAdmin
            ? '您当前以管理员身份登录，可管理图书、读者并办理借阅归还业务。'
            : '欢迎使用图书管理系统，以下为图书馆整体数据概览。' }}
        </p>
      </div>
      <div class="welcome-actions">
        <el-button v-if="isAdmin" type="primary" :icon="Plus" @click="router.push('/borrow')">办理借阅</el-button>
        <el-button :icon="Tickets" @click="router.push('/records')">借阅记录</el-button>
        <el-button :icon="Refresh" :loading="loading" @click="loadDashboard">刷新数据</el-button>
      </div>
    </div>

    <el-alert
      v-if="statsError"
      title="统计数据加载失败，请检查服务状态后点击刷新数据重试。"
      type="error"
      :closable="false"
      show-icon
    />

    <div v-loading="loading" class="stat-grid">
      <div v-for="card in statCards" :key="card.label" class="stat-card">
        <div class="stat-icon" :class="card.tone">
          <el-icon :size="24"><component :is="card.icon" /></el-icon>
        </div>
        <div class="stat-body">
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-value">{{ card.value }}<span class="stat-unit">{{ card.unit }}</span></div>
          <div class="stat-hint">{{ card.hint }}</div>
        </div>
      </div>
    </div>

    <el-row :gutter="16" class="dashboard-row">
      <el-col :xs="24" :lg="14">
        <el-card shadow="never" class="content-card chart-card">
          <template #header>
            <div class="card-toolbar">
              <span class="title">图书分类统计</span>
              <span class="total-text">{{ categoryStats.length ? `共 ${categoryStats.length} 个分类` : '' }}</span>
            </div>
          </template>
          <div v-loading="loading" class="chart-wrap">
            <div v-if="categoryStats.length > 0" ref="categoryChartRef" class="chart"></div>
            <el-empty v-else-if="!loading" description="暂无图书分类数据" :image-size="72" />
            <div v-else class="chart-placeholder"></div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="10">
        <el-card shadow="never" class="content-card chart-card">
          <template #header>
            <div class="card-toolbar">
              <span class="title">借阅状态统计</span>
              <span class="total-text">{{ borrowStatusTotal > 0 ? `共 ${borrowStatusTotal} 条借阅记录` : '' }}</span>
            </div>
          </template>
          <div v-loading="loading" class="chart-wrap">
            <div v-if="borrowStatusTotal > 0" ref="statusChartRef" class="chart"></div>
            <el-empty v-else-if="!loading" description="暂无借阅记录数据" :image-size="72" />
            <div v-else class="chart-placeholder"></div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="dashboard-row">
      <el-col :xs="24" :lg="16">
        <el-card shadow="never" class="content-card">
          <template #header>
            <div class="card-toolbar">
              <span class="title">最近借阅记录</span>
              <el-button link type="primary" @click="router.push('/records')">查看全部</el-button>
            </div>
          </template>
          <div class="table-wrap">
            <el-table v-loading="loading" :data="recentRecords" empty-text="加载中">
              <el-table-column prop="bookName" label="图书名称" min-width="180" show-overflow-tooltip />
              <el-table-column prop="readerName" label="读者" min-width="90" />
              <el-table-column label="借阅时间" min-width="160">
                <template #default="{ row }">{{ formatDateTime(row.borrowTime) }}</template>
              </el-table-column>
              <el-table-column label="状态" width="96" align="center">
                <template #default="{ row }">
                  <el-tag
                    :type="row.status === 'BORROWED' ? 'warning' : 'success'"
                    effect="light"
                    size="small"
                    class="status-tag"
                  >
                    {{ row.status === 'BORROWED' ? '借阅中' : '已归还' }}
                  </el-tag>
                </template>
              </el-table-column>
              <template #empty>
                <el-empty
                  :description="recentError ? '借阅记录加载失败，请点击刷新数据重试' : '暂无借阅记录'"
                  :image-size="64"
                />
              </template>
            </el-table>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="8">
        <div class="side-column">
          <el-card shadow="never" class="content-card">
            <template #header>
              <span class="title">快捷入口</span>
            </template>
            <div class="quick-grid">
              <button type="button" class="quick-item" @click="router.push('/books')">
                <el-icon><Reading /></el-icon>
                <span>图书列表</span>
              </button>
              <button v-if="isAdmin" type="button" class="quick-item" @click="router.push('/readers')">
                <el-icon><User /></el-icon>
                <span>读者管理</span>
              </button>
              <button v-if="isAdmin" type="button" class="quick-item" @click="router.push('/borrow')">
                <el-icon><Collection /></el-icon>
                <span>借阅办理</span>
              </button>
              <button type="button" class="quick-item" @click="router.push('/records')">
                <el-icon><Tickets /></el-icon>
                <span>借阅记录</span>
              </button>
              <button type="button" class="quick-item" @click="router.push('/profile')">
                <el-icon><UserFilled /></el-icon>
                <span>个人信息</span>
              </button>
            </div>
          </el-card>

          <el-card shadow="never" class="content-card">
            <template #header>
              <span class="title">服务状态</span>
            </template>
            <div class="service-row">
              <span>后端服务</span>
              <el-tag :type="health?.status === 'UP' ? 'success' : 'danger'" size="small" effect="light">
                {{ health ? health.status : '未知' }}
              </el-tag>
            </div>
            <div class="service-row">
              <span>数据库连接</span>
              <el-tag :type="health?.database === 'UP' ? 'success' : 'danger'" size="small" effect="light">
                {{ health ? health.database : '未知' }}
              </el-tag>
            </div>
            <div class="service-row">
              <span>服务器时间</span>
              <span class="service-value">{{ health?.time || '-' }}</span>
            </div>
          </el-card>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, markRaw, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts/core'
import { BarChart, PieChart } from 'echarts/charts'
import { GraphicComponent, GridComponent, LegendComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import {
  CircleCheck,
  Clock,
  Collection,
  Plus,
  Reading,
  Refresh,
  Tickets,
  User,
  UserFilled
} from '@element-plus/icons-vue'
import { getDashboardStats } from '@/api/dashboard'
import { getBorrowRecords } from '@/api/borrow'
import { getHealth } from '@/api/system'
import { useAuthStore } from '@/stores/auth'
import { formatDateTime } from '@/utils/format'

echarts.use([
  BarChart,
  PieChart,
  GridComponent,
  TooltipComponent,
  LegendComponent,
  GraphicComponent,
  CanvasRenderer
])

const authStore = useAuthStore()
const router = useRouter()

const loading = ref(false)
const statsError = ref(false)
const recentError = ref(false)
const health = ref(null)
const recentRecords = ref([])
const stats = ref(createEmptyStats())

const categoryChartRef = ref(null)
const statusChartRef = ref(null)
let categoryChart = null
let statusChart = null

const isAdmin = computed(() => authStore.isAdmin)
const displayName = computed(() => authStore.user?.realName || authStore.user?.username || '用户')
const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 12) return '上午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

const categoryStats = computed(() => stats.value.categoryStats || [])
const borrowStatusTotal = computed(() => stats.value.borrowedCount + stats.value.returnedCount)

const statCards = computed(() => [
  {
    label: '图书总数量',
    value: stats.value.totalBookCount,
    unit: '本',
    icon: markRaw(Collection),
    tone: 'blue',
    hint: '馆藏图书总册数'
  },
  {
    label: '图书种类数量',
    value: stats.value.bookTypeCount,
    unit: '种',
    icon: markRaw(Reading),
    tone: 'cyan',
    hint: '不同图书种类数'
  },
  {
    label: '读者总人数',
    value: stats.value.readerCount,
    unit: '人',
    icon: markRaw(User),
    tone: 'indigo',
    hint: '已登记读者'
  },
  {
    label: '当前借阅数量',
    value: stats.value.borrowedCount,
    unit: '条',
    icon: markRaw(Clock),
    tone: 'amber',
    hint: '尚未归还'
  },
  {
    label: '已归还数量',
    value: stats.value.returnedCount,
    unit: '条',
    icon: markRaw(CircleCheck),
    tone: 'green',
    hint: '已完成归还'
  },
  {
    label: '当前可借阅图书数量',
    value: stats.value.availableBookCount,
    unit: '本',
    icon: markRaw(Tickets),
    tone: 'teal',
    hint: '当前可借出的馆藏册数'
  }
])

function createEmptyStats() {
  return {
    totalBookCount: 0,
    bookTypeCount: 0,
    readerCount: 0,
    borrowedCount: 0,
    returnedCount: 0,
    availableBookCount: 0,
    categoryStats: []
  }
}

function normalizeStats(data) {
  return {
    totalBookCount: Number(data?.totalBookCount) || 0,
    bookTypeCount: Number(data?.bookTypeCount) || 0,
    readerCount: Number(data?.readerCount) || 0,
    borrowedCount: Number(data?.borrowedCount) || 0,
    returnedCount: Number(data?.returnedCount) || 0,
    availableBookCount: Number(data?.availableBookCount) || 0,
    categoryStats: Array.isArray(data?.categoryStats)
      ? data.categoryStats.map((item) => ({
          category: item.category || '未分类',
          count: Number(item.count) || 0
        }))
      : []
  }
}

function renderCharts() {
  // 元素被移除时清理旧实例，避免残留
  if (!categoryChartRef.value && categoryChart) {
    categoryChart.dispose()
    categoryChart = null
  }
  if (!statusChartRef.value && statusChart) {
    statusChart.dispose()
    statusChart = null
  }

  if (categoryChartRef.value && categoryStats.value.length > 0) {
    if (!categoryChart) {
      categoryChart = echarts.init(categoryChartRef.value)
    }
    const chartData = [...categoryStats.value].reverse()
    categoryChart.setOption(
      {
        animationDuration: 300,
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'shadow' },
          formatter: (params) => {
            const item = params[0]
            return `${item.name}：${item.value} 种`
          }
        },
        grid: { left: 12, right: 34, top: 8, bottom: 8, containLabel: true },
        xAxis: {
          type: 'value',
          minInterval: 1,
          axisLine: { show: false },
          axisTick: { show: false },
          axisLabel: { color: '#6b7280' },
          splitLine: { lineStyle: { color: '#eef2f7', type: 'dashed' } }
        },
        yAxis: {
          type: 'category',
          data: chartData.map((item) => item.category),
          axisLine: { show: false },
          axisTick: { show: false },
          axisLabel: { color: '#374151', fontSize: 12 }
        },
        series: [
          {
            name: '图书种类',
            type: 'bar',
            barMaxWidth: 18,
            data: chartData.map((item) => item.count),
            itemStyle: { color: '#3b82f6', borderRadius: [0, 4, 4, 0] },
            label: { show: true, position: 'right', color: '#4b5563', fontSize: 12 }
          }
        ]
      },
      true
    )
    categoryChart.resize()
  }

  if (statusChartRef.value && borrowStatusTotal.value > 0) {
    if (!statusChart) {
      statusChart = echarts.init(statusChartRef.value)
    }
    const borrowed = stats.value.borrowedCount
    const returned = stats.value.returnedCount
    statusChart.setOption(
      {
        animationDuration: 300,
        tooltip: {
          trigger: 'item',
          formatter: '{b}：{c} 条（{d}%）'
        },
        legend: {
          bottom: 0,
          icon: 'circle',
          itemWidth: 9,
          itemHeight: 9,
          textStyle: { color: '#4b5563', fontSize: 12 }
        },
        graphic: [
          {
            type: 'text',
            left: 'center',
            top: '35%',
            style: {
              text: String(borrowStatusTotal.value),
              fontSize: 24,
              fontWeight: 600,
              fill: '#111827'
            }
          },
          {
            type: 'text',
            left: 'center',
            top: '49%',
            style: {
              text: '借阅总数',
              fontSize: 12,
              fill: '#6b7280'
            }
          }
        ],
        series: [
          {
            name: '借阅状态',
            type: 'pie',
            radius: ['50%', '70%'],
            center: ['50%', '43%'],
            avoidLabelOverlap: true,
            minAngle: 2,
            itemStyle: { borderColor: '#fff', borderWidth: 2 },
            label: { show: false },
            labelLine: { show: false },
            data: [
              { name: '借阅中', value: borrowed, itemStyle: { color: '#f59e0b' } },
              { name: '已归还', value: returned, itemStyle: { color: '#10b981' } }
            ]
          }
        ]
      },
      true
    )
    statusChart.resize()
  }
}

function handleResize() {
  categoryChart?.resize()
  statusChart?.resize()
}

async function loadDashboard() {
  loading.value = true
  try {
    const [statsResult, recordsResult, healthResult] = await Promise.allSettled([
      getDashboardStats(),
      getBorrowRecords({ page: 1, size: 5 }),
      getHealth()
    ])

    if (statsResult.status === 'fulfilled' && statsResult.value) {
      stats.value = normalizeStats(statsResult.value)
      statsError.value = false
    } else {
      statsError.value = true
    }

    if (recordsResult.status === 'fulfilled' && recordsResult.value) {
      recentRecords.value = recordsResult.value.records || []
      recentError.value = false
    } else {
      recentRecords.value = []
      recentError.value = true
    }

    health.value = healthResult.status === 'fulfilled' ? healthResult.value : null

    await nextTick()
    renderCharts()
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
  loadDashboard()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  categoryChart?.dispose()
  statusChart?.dispose()
  categoryChart = null
  statusChart = null
})
</script>

<style scoped>
.welcome-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  padding: 22px 24px;
  border-radius: var(--app-card-radius);
  color: #fff;
  background: linear-gradient(120deg, #1e40af 0%, #2563eb 55%, #3b82f6 100%);
  box-shadow: 0 8px 24px rgba(37, 99, 235, 0.18);
}

.welcome-card h2 {
  margin: 0 0 8px;
  font-size: 21px;
  font-weight: 600;
}

.welcome-card p {
  margin: 0;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.82);
  line-height: 1.6;
}

.welcome-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.welcome-actions .el-button {
  border: none;
}

.welcome-actions .el-button--primary {
  color: #1d4ed8;
  background-color: #fff;
}

.welcome-actions .el-button--primary:hover {
  color: #1e40af;
  background-color: #eff6ff;
}

.welcome-actions .el-button:not(.el-button--primary) {
  color: #fff;
  background-color: rgba(255, 255, 255, 0.16);
}

.welcome-actions .el-button:not(.el-button--primary):hover {
  background-color: rgba(255, 255, 255, 0.24);
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 18px 20px;
  border-radius: var(--app-card-radius);
  background-color: #fff;
  border: 1px solid var(--app-border);
  box-shadow: 0 2px 10px rgba(30, 64, 175, 0.04);
}

.stat-icon {
  width: 48px;
  height: 48px;
  flex-shrink: 0;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-icon.blue {
  color: #2563eb;
  background-color: #eff6ff;
}

.stat-icon.cyan {
  color: #0891b2;
  background-color: #ecfeff;
}

.stat-icon.indigo {
  color: #4f46e5;
  background-color: #eef2ff;
}

.stat-icon.amber {
  color: #d97706;
  background-color: #fffbeb;
}

.stat-icon.green {
  color: #059669;
  background-color: #ecfdf5;
}

.stat-icon.teal {
  color: #0d9488;
  background-color: #f0fdfa;
}

.stat-body {
  min-width: 0;
}

.stat-label {
  font-size: 13px;
  color: var(--app-text-secondary);
}

.stat-value {
  margin: 4px 0 2px;
  font-size: 24px;
  font-weight: 600;
  line-height: 1.2;
  color: #111827;
}

.stat-unit {
  margin-left: 4px;
  font-size: 12px;
  font-weight: 400;
  color: #9ca3af;
}

.stat-hint {
  font-size: 12px;
  color: #9ca3af;
}

.dashboard-row .el-col {
  margin-bottom: 16px;
}

.chart-wrap {
  height: 288px;
  padding: 6px 12px 10px;
}

.chart,
.chart-placeholder {
  width: 100%;
  height: 100%;
}

.chart-wrap .el-empty {
  height: 100%;
  padding: 0;
}

.table-wrap {
  padding: 4px 16px 16px;
}

.side-column {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.quick-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 14px;
  border-radius: 9px;
  border: 1px solid #e8eef7;
  background-color: #f8fbff;
  color: #374151;
  font-size: 13px;
  cursor: pointer;
  transition: background-color 0.15s, border-color 0.15s, color 0.15s;
}

.quick-item .el-icon {
  color: #2563eb;
  font-size: 17px;
}

.quick-item:hover {
  border-color: #bfdbfe;
  background-color: #eff6ff;
  color: #1d4ed8;
}

.service-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 7px 0;
  font-size: 13px;
  color: #4b5563;
}

.service-value {
  font-size: 12px;
  color: #6b7280;
}

@media (max-width: 1200px) {
  .stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 640px) {
  .stat-grid {
    grid-template-columns: 1fr;
  }

  .chart-wrap {
    height: 250px;
    padding: 4px 6px 8px;
  }
}
</style>
