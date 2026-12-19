<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2>图书管理</h2>
        <p>{{ isAdmin
          ? '维护馆藏图书信息，支持搜索、分类筛选、分页查看与增删改操作。'
          : '查看馆藏图书信息，支持搜索与分类筛选。' }}</p>
      </div>
      <el-button v-if="isAdmin" type="primary" :icon="Plus" @click="openCreate">新增图书</el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" :model="query" class="filter-form" @submit.prevent="handleSearch">
        <el-form-item label="关键字">
          <el-input
            v-model="query.keyword"
            placeholder="请输入书名或作者"
            clearable
            style="width: 210px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="query.category" placeholder="全部分类" clearable style="width: 150px">
            <el-option v-for="item in categoryOptions" :key="item" :label="item" :value="item" />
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
          <span class="title">图书列表</span>
          <span class="total-text">共 {{ total }} 本图书</span>
        </div>
      </template>

      <el-table v-loading="loading" :data="books" stripe>
        <el-table-column prop="id" label="ID" width="64" align="center" />
        <el-table-column prop="isbn" label="ISBN" min-width="140" />
        <el-table-column prop="bookName" label="书名" min-width="220" show-overflow-tooltip />
        <el-table-column prop="author" label="作者" min-width="130" show-overflow-tooltip />
        <el-table-column prop="publisher" label="出版社" min-width="150" show-overflow-tooltip />
        <el-table-column label="分类" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.category" size="small" effect="plain">{{ row.category }}</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="价格" width="100" align="right">
          <template #default="{ row }">{{ formatPrice(row.price) }}</template>
        </el-table-column>
        <el-table-column label="馆藏 / 可借" width="112" align="center">
          <template #default="{ row }">
            <span class="stock-text">
              {{ row.totalStock }} /
              <b :class="{ 'stock-empty': row.availableStock === 0 }">{{ row.availableStock }}</b>
            </span>
          </template>
        </el-table-column>
        <el-table-column v-if="isAdmin" label="操作" width="150" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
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
          @current-change="loadBooks"
          @size-change="handleSizeChange"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogMode === 'create' ? '新增图书' : '编辑图书'"
      width="680px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="92px" status-icon>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="ISBN" prop="isbn">
              <el-input v-model="form.isbn" placeholder="例如：9787115428028" maxlength="20" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="书名" prop="bookName">
              <el-input v-model="form.bookName" placeholder="请输入书名" maxlength="100" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="作者" prop="author">
              <el-input v-model="form.author" placeholder="请输入作者" maxlength="100" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出版社" prop="publisher">
              <el-input v-model="form.publisher" placeholder="请输入出版社" maxlength="100" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类" prop="category">
              <el-select v-model="form.category" placeholder="请选择分类" clearable style="width: 100%">
                <el-option v-for="item in categoryOptions" :key="item" :label="item" :value="item" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="价格" prop="price">
              <el-input-number
                v-model="form.price"
                :min="0"
                :max="99999999.99"
                :precision="2"
                :step="1"
                controls-position="right"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="馆藏总数" prop="totalStock">
              <el-input-number
                v-model="form.totalStock"
                :min="0"
                :max="99999"
                :step="1"
                step-strictly
                controls-position="right"
                style="width: 100%"
                @change="revalidateStock"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="可借数量" prop="availableStock">
              <el-input-number
                v-model="form.availableStock"
                :min="0"
                :max="99999"
                :step="1"
                step-strictly
                controls-position="right"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="图书简介" prop="description">
              <el-input
                v-model="form.description"
                type="textarea"
                :rows="3"
                placeholder="请输入图书简介（选填）"
                maxlength="2000"
                show-word-limit
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">
          {{ dialogMode === 'create' ? '确认新增' : '保存修改' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Edit, Plus, Refresh, Search } from '@element-plus/icons-vue'
import { createBook, deleteBook, getBooks, updateBook } from '@/api/book'
import { useAuthStore } from '@/stores/auth'
import { formatPrice } from '@/utils/format'

const authStore = useAuthStore()
const isAdmin = computed(() => authStore.isAdmin)

const categoryOptions = ['计算机', '文学', '历史', '科学', '经济管理', '艺术', '哲学']

const loading = ref(false)
const submitting = ref(false)
const books = ref([])
const total = ref(0)
const query = reactive({
  page: 1,
  size: 10,
  keyword: '',
  category: ''
})

const emptyDescription = computed(() => {
  return query.keyword.trim() || query.category ? '未找到符合条件的图书' : '暂无图书数据'
})

async function loadBooks() {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.keyword.trim()) {
      params.keyword = query.keyword.trim()
    }
    if (query.category) {
      params.category = query.category
    }
    const data = await getBooks(params)
    books.value = data.records || []
    total.value = data.total || 0
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.page = 1
  loadBooks()
}

function handleReset() {
  query.keyword = ''
  query.category = ''
  query.page = 1
  loadBooks()
}

function handleSizeChange() {
  query.page = 1
  loadBooks()
}

const dialogVisible = ref(false)
const dialogMode = ref('create')
const editingId = ref(null)
const formRef = ref()

function defaultForm() {
  return {
    isbn: '',
    bookName: '',
    author: '',
    publisher: '',
    category: '',
    price: 0,
    totalStock: 0,
    availableStock: 0,
    description: ''
  }
}

const form = reactive(defaultForm())

function validateAvailableStock(rule, value, callback) {
  if (value === null || value === undefined) {
    callback(new Error('请输入可借数量'))
    return
  }
  if (value < 0) {
    callback(new Error('可借数量不能小于0'))
    return
  }
  if (form.totalStock !== null && form.totalStock !== undefined && value > form.totalStock) {
    callback(new Error('可借数量不能大于馆藏总数'))
    return
  }
  callback()
}

const rules = {
  isbn: [
    { required: true, whitespace: true, message: '请输入ISBN', trigger: 'blur' },
    { pattern: /^[0-9Xx-]{10,20}$/, message: 'ISBN格式不正确（10-20位数字、X或-）', trigger: 'blur' }
  ],
  bookName: [
    { required: true, whitespace: true, message: '请输入书名', trigger: 'blur' },
    { max: 100, message: '书名不能超过100个字符', trigger: 'blur' }
  ],
  author: [
    { required: true, whitespace: true, message: '请输入作者', trigger: 'blur' },
    { max: 100, message: '作者不能超过100个字符', trigger: 'blur' }
  ],
  publisher: [{ max: 100, message: '出版社不能超过100个字符', trigger: 'blur' }],
  category: [{ max: 50, message: '分类不能超过50个字符', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'change' }],
  totalStock: [{ required: true, message: '请输入馆藏总数', trigger: 'change' }],
  availableStock: [{ required: true, validator: validateAvailableStock, trigger: 'change' }],
  description: [{ max: 2000, message: '图书简介不能超过2000个字符', trigger: 'blur' }]
}

function revalidateStock() {
  if (dialogVisible.value && form.availableStock !== null && form.availableStock !== undefined) {
    formRef.value?.validateField('availableStock').catch(() => {})
  }
}

function openCreate() {
  dialogMode.value = 'create'
  editingId.value = null
  Object.assign(form, defaultForm())
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

function openEdit(row) {
  dialogMode.value = 'edit'
  editingId.value = row.id
  Object.assign(form, {
    isbn: row.isbn || '',
    bookName: row.bookName || '',
    author: row.author || '',
    publisher: row.publisher || '',
    category: row.category || '',
    price: Number(row.price) || 0,
    totalStock: row.totalStock ?? 0,
    availableStock: row.availableStock ?? 0,
    description: row.description || ''
  })
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

function resetForm() {
  formRef.value?.resetFields()
  Object.assign(form, defaultForm())
  editingId.value = null
  formRef.value?.clearValidate()
}

async function submitForm() {
  if (submitting.value) {
    return
  }
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  submitting.value = true
  const payload = {
    isbn: form.isbn.trim(),
    bookName: form.bookName.trim(),
    author: form.author.trim(),
    publisher: form.publisher.trim() || null,
    category: form.category || null,
    price: form.price,
    totalStock: form.totalStock,
    availableStock: form.availableStock,
    description: form.description.trim() || null
  }
  try {
    if (dialogMode.value === 'create') {
      await createBook(payload)
      ElMessage.success('新增图书成功')
    } else {
      await updateBook(editingId.value, payload)
      ElMessage.success('修改图书成功')
    }
    dialogVisible.value = false
    await loadBooks()
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确定要删除图书《${row.bookName}》吗？删除后不可恢复。`,
      '删除确认',
      {
        confirmButtonText: '确认删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
  } catch {
    return
  }
  try {
    await deleteBook(row.id)
    ElMessage.success('删除成功')
    if (books.value.length === 1 && query.page > 1) {
      query.page -= 1
    }
    await loadBooks()
  } catch {
    // 错误提示由 Axios 拦截器统一处理（如存在未归还借阅记录会返回 409）
  }
}

onMounted(loadBooks)
</script>

<style scoped>
.stock-text {
  font-size: 13px;
  color: #4b5563;
}

.stock-text b {
  font-weight: 600;
  color: #1d4ed8;
}
</style>
