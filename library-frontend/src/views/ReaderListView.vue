<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2>读者管理</h2>
        <p>维护读者档案信息，支持按编号、姓名、手机号搜索。</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">添加读者</el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" class="filter-form" @submit.prevent="handleSearch">
        <el-form-item label="关键字">
          <el-input
            v-model="keyword"
            placeholder="读者编号 / 姓名 / 手机号 / 邮箱"
            clearable
            style="width: 260px"
            @keyup.enter="handleSearch"
          />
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
          <span class="title">读者列表</span>
          <span class="total-text">共 {{ filteredReaders.length }} 位读者</span>
        </div>
      </template>

      <el-table v-loading="loading" :data="filteredReaders" stripe>
        <el-table-column prop="id" label="ID" width="64" align="center" />
        <el-table-column prop="readerNo" label="读者编号" min-width="130" />
        <el-table-column prop="readerName" label="姓名" min-width="100" />
        <el-table-column label="性别" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.gender === '男' ? 'primary' : 'danger'" size="small" effect="plain">
              {{ row.gender }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" min-width="130" />
        <el-table-column prop="email" label="邮箱" min-width="190" show-overflow-tooltip>
          <template #default="{ row }">{{ row.email || '-' }}</template>
        </el-table-column>
        <el-table-column label="创建时间" min-width="165">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty :description="emptyDescription" :image-size="72" />
        </template>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogMode === 'create' ? '添加读者' : '编辑读者'"
      width="560px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="92px" status-icon>
        <el-form-item label="读者编号" prop="readerNo">
          <el-input v-model="form.readerNo" placeholder="例如：R2026009" maxlength="30" />
        </el-form-item>
        <el-form-item label="姓名" prop="readerName">
          <el-input v-model="form.readerName" placeholder="请输入读者姓名" maxlength="50" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio value="男">男</el-radio>
            <el-radio value="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入11位手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱（选填）" maxlength="100" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">
          {{ dialogMode === 'create' ? '确认添加' : '保存修改' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Edit, Plus, Refresh, Search } from '@element-plus/icons-vue'
import { createReader, deleteReader, getReaders, updateReader } from '@/api/reader'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const submitting = ref(false)
const readers = ref([])
const keyword = ref('')
const appliedKeyword = ref('')

const filteredReaders = computed(() => {
  const word = appliedKeyword.value.trim().toLowerCase()
  if (!word) {
    return readers.value
  }
  return readers.value.filter((reader) => {
    const fields = [reader.readerNo, reader.readerName, reader.phone, reader.email]
    return fields.some((field) => String(field || '').toLowerCase().includes(word))
  })
})

const emptyDescription = computed(() => {
  return appliedKeyword.value.trim() ? '未找到匹配的读者' : '暂无读者数据'
})

async function loadReaders() {
  loading.value = true
  try {
    const data = await getReaders()
    readers.value = data || []
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  appliedKeyword.value = keyword.value
}

function handleReset() {
  keyword.value = ''
  appliedKeyword.value = ''
}

const dialogVisible = ref(false)
const dialogMode = ref('create')
const editingId = ref(null)
const formRef = ref()

function defaultForm() {
  return {
    readerNo: '',
    readerName: '',
    gender: '男',
    phone: '',
    email: ''
  }
}

const form = reactive(defaultForm())

const rules = {
  readerNo: [
    { required: true, whitespace: true, message: '请输入读者编号', trigger: 'blur' },
    { max: 30, message: '读者编号不能超过30个字符', trigger: 'blur' }
  ],
  readerName: [
    { required: true, whitespace: true, message: '请输入读者姓名', trigger: 'blur' },
    { max: 50, message: '读者姓名不能超过50个字符', trigger: 'blur' }
  ],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的11位手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' },
    { max: 100, message: '邮箱不能超过100个字符', trigger: 'blur' }
  ]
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
    readerNo: row.readerNo || '',
    readerName: row.readerName || '',
    gender: row.gender || '男',
    phone: row.phone || '',
    email: row.email || ''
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
    readerNo: form.readerNo.trim(),
    readerName: form.readerName.trim(),
    gender: form.gender,
    phone: form.phone.trim(),
    email: form.email.trim() || null
  }
  try {
    if (dialogMode.value === 'create') {
      await createReader(payload)
      ElMessage.success('添加读者成功')
    } else {
      await updateReader(editingId.value, payload)
      ElMessage.success('修改读者成功')
    }
    dialogVisible.value = false
    await loadReaders()
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确定要删除读者「${row.readerName}（${row.readerNo}）」吗？删除后不可恢复。`,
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
    await deleteReader(row.id)
    ElMessage.success('删除成功')
    await loadReaders()
  } catch {
    // 错误提示由 Axios 拦截器统一处理（如存在未归还借阅记录会返回 409）
  }
}

onMounted(loadReaders)
</script>
