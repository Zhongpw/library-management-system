<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2>借阅管理</h2>
        <p>选择读者和图书办理借阅，查看当前借阅中的记录并办理归还。</p>
      </div>
      <el-button :icon="Refresh" :loading="loading || activeLoading" @click="refreshData">刷新数据</el-button>
    </div>

    <el-row :gutter="16" class="borrow-top-row">
      <el-col :xs="24" :lg="13">
        <el-card v-loading="loading" shadow="never" class="content-card">
          <template #header>
            <span class="title">办理借阅</span>
          </template>
          <el-form
            ref="borrowFormRef"
            :model="borrowForm"
            :rules="borrowRules"
            label-width="80px"
            class="borrow-form"
          >
            <el-form-item label="选择读者" prop="readerId">
              <el-select
                v-model="borrowForm.readerId"
                filterable
                clearable
                :loading="loading"
                no-data-text="暂无读者数据"
                placeholder="请选择读者（可按姓名或编号搜索）"
                style="width: 100%"
              >
                <el-option
                  v-for="reader in readers"
                  :key="reader.id"
                  :label="`${reader.readerName}（${reader.readerNo}）`"
                  :value="reader.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="选择图书" prop="bookId">
              <el-select
                v-model="borrowForm.bookId"
                filterable
                clearable
                :loading="loading"
                no-data-text="暂无可借图书"
                placeholder="请选择图书（按书名或作者搜索）"
                style="width: 100%"
              >
                <el-option
                  v-for="book in books"
                  :key="book.id"
                  :label="`${book.bookName}（可借 ${book.availableStock} 本）`"
                  :value="book.id"
                  :disabled="book.availableStock <= 0"
                />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :icon="Collection" :loading="submitting" @click="handleBorrow">
                办理借阅
              </el-button>
              <el-button @click="resetBorrowForm">清空选择</el-button>
            </el-form-item>
          </el-form>
          <el-alert
            v-if="books.length > 0 && availableBookCount === 0"
            title="当前所有图书的可借库存均为 0，暂时无法办理借阅。"
            type="warning"
            :closable="false"
            show-icon
          />
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="11">
        <el-card shadow="never" class="content-card book-preview">
          <template #header>
            <div class="card-toolbar">
              <span class="title">借阅信息确认</span>
              <el-tag
                v-if="selectedBook"
                :type="selectedBook.availableStock > 0 ? 'success' : 'danger'"
                effect="light"
                size="small"
              >
                可借 {{ selectedBook.availableStock }} / 馆藏 {{ selectedBook.totalStock }}
              </el-tag>
            </div>
          </template>

          <template v-if="selectedBook">
            <h3 class="preview-title">{{ selectedBook.bookName }}</h3>
            <div class="preview-tags">
              <el-tag v-if="selectedBook.category" size="small" effect="plain">{{ selectedBook.category }}</el-tag>
              <span class="preview-price">{{ formatPrice(selectedBook.price) }}</span>
            </div>
            <div class="preview-grid">
              <div class="preview-item">
                <span>作者</span>
                <b>{{ selectedBook.author }}</b>
              </div>
              <div class="preview-item">
                <span>出版社</span>
                <b>{{ selectedBook.publisher || '-' }}</b>
              </div>
              <div class="preview-item">
                <span>ISBN</span>
                <b>{{ selectedBook.isbn }}</b>
              </div>
              <div class="preview-item">
                <span>馆藏总数</span>
                <b>{{ selectedBook.totalStock }} 本</b>
              </div>
            </div>
            <div class="preview-desc">{{ selectedBook.description || '暂无图书简介' }}</div>
            <div v-if="selectedReader" class="preview-reader">
              <el-icon><User /></el-icon>
              <span>借阅人：{{ selectedReader.readerName }}（{{ selectedReader.readerNo }}）</span>
            </div>
            <div v-else class="preview-reader muted">
              <el-icon><User /></el-icon>
              <span>尚未选择读者</span>
            </div>
          </template>
          <el-empty v-else description="选择图书后查看库存与图书信息" :image-size="76" />
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="card-toolbar">
          <span class="title">借阅中的记录</span>
          <span class="total-text">共 {{ activeTotal }} 条待归还记录</span>
        </div>
      </template>

      <el-table v-loading="activeLoading" :data="activeRecords" stripe>
        <el-table-column prop="id" label="记录ID" width="80" align="center" />
        <el-table-column prop="bookName" label="图书名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="readerName" label="读者姓名" min-width="100" />
        <el-table-column prop="readerNo" label="读者编号" min-width="120" />
        <el-table-column label="借阅时间" min-width="165">
          <template #default="{ row }">{{ formatDateTime(row.borrowTime) }}</template>
        </el-table-column>
        <el-table-column label="借阅状态" width="100" align="center">
          <template #default>
            <el-tag type="warning" effect="light" size="small" class="status-tag">借阅中</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" plain size="small" :icon="Check" @click="handleReturn(row)">
              办理归还
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="当前没有借阅中的记录" :image-size="72" />
        </template>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="activePage"
          v-model:page-size="activeSize"
          :total="activeTotal"
          :page-sizes="[5, 10, 20]"
          layout="total, sizes, prev, pager, next"
          background
          @current-change="loadActiveRecords"
          @size-change="handleActiveSizeChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Check, Collection, Refresh, User } from '@element-plus/icons-vue'
import { getReaders } from '@/api/reader'
import { getBooks } from '@/api/book'
import { borrowBook, getBorrowRecords, returnBook } from '@/api/borrow'
import { formatDateTime, formatPrice } from '@/utils/format'

const loading = ref(false)
const submitting = ref(false)
const readers = ref([])
const books = ref([])

const activeLoading = ref(false)
const activeRecords = ref([])
const activeTotal = ref(0)
const activePage = ref(1)
const activeSize = ref(10)

const borrowFormRef = ref()
const borrowForm = reactive({
  readerId: null,
  bookId: null
})

const borrowRules = {
  readerId: [{ required: true, message: '请选择读者', trigger: 'change' }],
  bookId: [{ required: true, message: '请选择图书', trigger: 'change' }]
}

const selectedReader = computed(() => readers.value.find((reader) => reader.id === borrowForm.readerId) || null)
const selectedBook = computed(() => books.value.find((book) => book.id === borrowForm.bookId) || null)
const availableBookCount = computed(() => books.value.filter((book) => book.availableStock > 0).length)

async function loadOptions() {
  loading.value = true
  try {
    const [readerList, bookPage] = await Promise.all([
      getReaders(),
      getBooks({ page: 1, size: 100 })
    ])
    readers.value = readerList || []
    books.value = bookPage.records || []
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  } finally {
    loading.value = false
  }
}

async function loadActiveRecords() {
  activeLoading.value = true
  try {
    const data = await getBorrowRecords({
      page: activePage.value,
      size: activeSize.value,
      status: 'BORROWED'
    })
    activeRecords.value = data.records || []
    activeTotal.value = data.total || 0
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  } finally {
    activeLoading.value = false
  }
}

function handleActiveSizeChange() {
  activePage.value = 1
  loadActiveRecords()
}

async function refreshData() {
  await Promise.all([loadOptions(), loadActiveRecords()])
}

function resetBorrowForm() {
  borrowFormRef.value?.resetFields()
}

async function handleBorrow() {
  if (submitting.value) {
    return
  }
  const valid = await borrowFormRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  submitting.value = true
  try {
    await borrowBook({
      readerId: borrowForm.readerId,
      bookId: borrowForm.bookId
    })
    ElMessage.success('借阅办理成功')
    borrowForm.bookId = null
    nextTick(() => borrowFormRef.value?.clearValidate('bookId'))
    await Promise.all([loadOptions(), loadActiveRecords()])
  } catch {
    // 错误提示由 Axios 拦截器统一处理（如库存不足）
  } finally {
    submitting.value = false
  }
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
    if (activeRecords.value.length === 1 && activePage.value > 1) {
      activePage.value -= 1
    }
    await Promise.all([loadActiveRecords(), loadOptions()])
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  }
}

onMounted(refreshData)
</script>

<style scoped>
.borrow-top-row .el-col {
  margin-bottom: 16px;
}

.borrow-form {
  padding-top: 4px;
}

.book-preview {
  min-height: 100%;
}

.preview-title {
  margin: 2px 0 10px;
  font-size: 18px;
  font-weight: 600;
  color: #111827;
  line-height: 1.4;
}

.preview-tags {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.preview-price {
  font-size: 15px;
  font-weight: 600;
  color: #2563eb;
}

.preview-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px 18px;
  padding: 14px 16px;
  border-radius: 9px;
  background-color: #f8fbff;
}

.preview-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.preview-item span {
  font-size: 12px;
  color: #9ca3af;
}

.preview-item b {
  font-size: 13px;
  font-weight: 500;
  color: #374151;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.preview-desc {
  margin-top: 14px;
  font-size: 13px;
  line-height: 1.7;
  color: #6b7280;
}

.preview-reader {
  margin-top: 14px;
  padding: 10px 12px;
  display: flex;
  align-items: center;
  gap: 8px;
  border-radius: 8px;
  font-size: 13px;
  color: #1d4ed8;
  background-color: #eff6ff;
}

.preview-reader.muted {
  color: #9ca3af;
  background-color: #f8fafc;
}
</style>
