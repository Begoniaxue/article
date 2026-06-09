<template>
  <div class="article-list">
    <el-card class="filter-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已下架" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="queryParams.categoryId" placeholder="全部分类" clearable style="width: 150px">
            <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="搜索标题/摘要" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchArticleList">
            <el-icon><Search /></el-icon> 搜索
          </el-button>
          <el-button @click="resetQuery">
            <el-icon><Refresh /></el-icon> 重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <div class="toolbar">
        <el-button type="primary" @click="goToNew">
          <el-icon><Plus /></el-icon> 新建文章
        </el-button>
      </div>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="250" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="article-title" @click="viewArticle(row)">{{ row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column label="标签" width="200">
          <template #default="{ row }">
            <el-tag v-for="tag in row.tags" :key="tag.id" size="small" style="margin-right: 5px">
              {{ tag.name }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <span :class="getStatusClass(row.status)">{{ getStatusText(row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="浏览量" width="100">
          <template #default="{ row }">
            <el-icon color="#606266"><View /></el-icon>
            <span style="margin-left: 5px">{{ row.viewCount || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="author" label="作者" width="100" />
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="editArticle(row)">
              <el-icon><Edit /></el-icon> 编辑
            </el-button>
            <el-button v-if="row.status === 0" size="small" type="success" @click="handlePublish(row)">
              <el-icon><CircleCheck /></el-icon> 发布
            </el-button>
            <el-button v-if="row.status === 1" size="small" type="warning" @click="handleOffline(row)">
              <el-icon><CircleClose /></el-icon> 下架
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon> 删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="pagination"
        background
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="queryParams.pageSize"
        :current-page="queryParams.pageNum"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </el-card>

    <el-dialog v-model="previewVisible" title="文章预览" width="800px">
      <div v-if="currentArticle" class="preview-content">
        <h2>{{ currentArticle.title }}</h2>
        <div class="preview-meta">
          <span>分类：{{ currentArticle.categoryName }}</span>
          <span>作者：{{ currentArticle.author }}</span>
          <span>浏览量：{{ currentArticle.viewCount }}</span>
        </div>
        <div class="markdown-body" v-html="htmlContent"></div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { marked } from 'marked'
import {
  getArticleList,
  publishArticle,
  offlineArticle,
  deleteArticle,
  incrementViewCount
} from '../api/article'
import { getCategoryList } from '../api/category'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const categories = ref([])
const previewVisible = ref(false)
const currentArticle = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  status: null,
  keyword: '',
  categoryId: null
})

const htmlContent = computed(() => {
  if (currentArticle.value) {
    return marked.parse(currentArticle.value.content || '')
  }
  return ''
})

const getStatusText = (status) => {
  const map = { 0: '草稿', 1: '已发布', 2: '已下架' }
  return map[status] || '未知'
}

const getStatusClass = (status) => {
  const map = {
    0: 'status-draft',
    1: 'status-published',
    2: 'status-offline'
  }
  return map[status] || ''
}

const fetchArticleList = async () => {
  loading.value = true
  try {
    const res = await getArticleList(queryParams)
    tableData.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

const fetchCategories = async () => {
  const res = await getCategoryList()
  categories.value = res
}

const resetQuery = () => {
  queryParams.pageNum = 1
  queryParams.status = null
  queryParams.keyword = ''
  queryParams.categoryId = null
  fetchArticleList()
}

const handleSizeChange = (size) => {
  queryParams.pageSize = size
  fetchArticleList()
}

const handleCurrentChange = (page) => {
  queryParams.pageNum = page
  fetchArticleList()
}

const goToNew = () => {
  router.push('/articles/new')
}

const editArticle = (row) => {
  router.push(`/articles/edit/${row.id}`)
}

const viewArticle = async (row) => {
  currentArticle.value = row
  previewVisible.value = true
  if (row.status === 1) {
    await incrementViewCount(row.id)
  }
}

const handlePublish = async (row) => {
  ElMessageBox.confirm(
    `确定要发布文章「${row.title}」吗？`,
    '发布确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    }
  ).then(async () => {
    await publishArticle(row.id)
    ElMessage.success('发布成功')
    fetchArticleList()
  }).catch(() => {})
}

const handleOffline = async (row) => {
  ElMessageBox.confirm(
    `确定要下架文章「${row.title}」吗？`,
    '下架确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    await offlineArticle(row.id)
    ElMessage.success('下架成功')
    fetchArticleList()
  }).catch(() => {})
}

const handleDelete = async (row) => {
  const isPublished = row.status === 1
  const message = isPublished
    ? `文章「${row.title}」已发布，确定要删除吗？此操作不可恢复！`
    : `确定要删除文章「${row.title}」吗？`

  ElMessageBox.confirm(message, '删除确认', {
    confirmButtonText: '确定删除',
    cancelButtonText: '取消',
    type: 'error',
    dangerouslyUseHTMLString: true
  }).then(async () => {
    await deleteArticle(row.id)
    ElMessage.success('删除成功')
    fetchArticleList()
  }).catch(() => {})
}

onMounted(() => {
  fetchCategories()
  fetchArticleList()
})
</script>

<style scoped>
.article-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}
.filter-card {
  padding: 15px;
}
.table-card {
  padding: 15px;
}
.toolbar {
  margin-bottom: 15px;
}
.article-title {
  color: #409eff;
  cursor: pointer;
}
.article-title:hover {
  text-decoration: underline;
}
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
.preview-content h2 {
  text-align: center;
  margin-bottom: 20px;
  color: #303133;
}
.preview-meta {
  text-align: center;
  color: #909399;
  font-size: 13px;
  margin-bottom: 20px;
  display: flex;
  gap: 20px;
  justify-content: center;
}
</style>
