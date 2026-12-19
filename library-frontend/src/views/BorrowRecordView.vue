<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2>借阅记录</h2>
        <p>{{ isAdmin
          ? '查看全部借阅记录，支持按读者姓名、图书名称和借阅状态筛选。'
          : '查看与本人账号关联的借阅记录，支持按图书名称和借阅状态筛选。' }}</p>
      </div>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" :model="query" class="filter-form" @submit.prevent="handleSearch">
        <el-form-item v-if="isAdmin" label="读者姓名">
          <el-input
            v-model="query.readerName"
            placeholder="请输入读者姓名"
            clearable
            style="width: 160px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="图书名称">
          <el-input
            v-model="query.bookName"
            placeholder="请输入图书名称"
            clearable
            style="width: 180px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="借阅状态">
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 140px">
            <el-option label="借阅中" value="BORROWED" />
            <el-option label="已归还" value="RETURNED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="card-toolbar">
          <span class="title">借阅记录列表</span>
          <span class="total-text">共 {{ total }} 条记录</span>
        </div>
      </template>

      <el-table v-loading="loading" :data="records" stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="bookName" label="图书名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="isbn" label="ISBN" min-width="140" />
        <el-table-column prop="readerName" label="读者姓名" min-width="95" />
        <el-table-column prop="readerNo" label="读者编号" min-width="120" />
        <el-table-column label="借阅时间" min-width="165">
          <template #default="{ row }">{{ formatDateTime(row.borrowTime) }}</template>
        </el-table-column>
        <el-table-column label="归还时间" min-width="165">
          <template #default="{ row }">{{ formatDateTime(row.returnTime) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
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
        <el-table-column v-if="isAdmin" label="操作" width="110" fixed="right" align="center">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'BORROWED'"
              type="primary"
              plain
              size="small"
              :icon="Check"
              @click="handleReturn(row)"
            >
              归还
            </el-button>
            <span v-else class="done-text">已完成</span>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty :description="emptyDescription" :image-size="72" />
        </template>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[5, 10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @current-change="loadRecords"
          @size-change="handleSizeChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Check, Refresh, Search } from '@element-plus/icons-vue'
import { getBorrowRecords, returnBook } from '@/api/borrow'
import { useAuthStore } from '@/stores/auth'
import { formatDateTime } from '@/utils/format'

const authStore = useAuthStore()
const isAdmin = computed(() => authStore.isAdmin)

const loading = ref(false)
const records = ref([])
const total = ref(0)

const query = reactive({
  page: 1,
  size: 10,
  readerName: '',
  bookName: '',
  status: ''
})

const emptyDescription = computed(() => {
  const hasFilter = query.readerName.trim() || query.bookName.trim() || query.status
  if (hasFilter) {
    return '未找到符合条件的借阅记录'
  }
  return isAdmin.value ? '暂无借阅记录' : '您暂无借阅记录'
})

async function loadRecords() {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.readerName.trim()) {
      params.readerName = query.readerName.trim()
    }
    if (query.bookName.trim()) {
      params.bookName = query.bookName.trim()
    }
    if (query.status) {
      params.status = query.status
    }
    const data = await getBorrowRecords(params)
    records.value = data.records || []
    total.value = data.total || 0
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.page = 1
  loadRecords()
}

function handleReset() {
  query.readerName = ''
  query.bookName = ''
  query.status = ''
  query.page = 1
  loadRecords()
}

function handleSizeChange() {
  query.page = 1
  loadRecords()
}

async function handleReturn(row) {
  try {
    await ElMessageBox.confirm(
      `确认为读者「${row.readerName}」办理《${row.bookName}》的归还吗？`,
      '归还确认',
      {
        confirmButtonText: '确认归还',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
  } catch {
    return
  }
  try {
    await returnBook(row.id)
    ElMessage.success('归还办理成功')
    if (records.value.length === 1 && query.page > 1) {
      query.page -= 1
    }
    await loadRecords()
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  }
}

onMounted(loadRecords)
</script>

<style scoped>
.done-text {
  font-size: 12px;
  color: #9ca3af;
}
</style>
