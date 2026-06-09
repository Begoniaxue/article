<template>
  <div class="article-edit">
    <el-card class="form-card">
      <el-form :model="form" label-width="100px" ref="formRef" style="width: 100%">
        <el-form-item label="标题" prop="title" :rules="{ required: true, message: '请输入标题', trigger: 'blur' }">
          <el-input v-model="form.title" placeholder="请输入文章标题" maxlength="200" show-word-limit />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分类">
              <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
                <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="标签">
              <el-select v-model="form.tagIds" multiple placeholder="请选择标签" style="width: 100%">
                <el-option v-for="tag in tags" :key="tag.id" :label="tag.name" :value="tag.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="作者">
          <el-input v-model="form.author" placeholder="请输入作者名" style="width: 50%" />
        </el-form-item>

        <el-form-item label="摘要">
          <el-input v-model="form.summary" type="textarea" :rows="2" placeholder="请输入文章摘要（可选）" maxlength="500" show-word-limit />
        </el-form-item>

        <el-form-item label="内容" style="width: 100%" label-position="top" class="content-form-item">
          <div class="editor-container">
            <div class="editor-toolbar">
              <span class="tab active">Markdown 编辑</span>
              <span class="tab" :class="{ active: previewMode === 'split' }" @click="togglePreview">
                {{ previewMode === 'split' ? '关闭预览' : '拆分预览' }}
              </span>
            </div>
            <div class="editor-wrapper" :class="{ 'split-view': previewMode === 'split' }">
              <div class="editor-area">
                <el-input
                  v-model="form.content"
                  type="textarea"
                  :rows="20"
                  placeholder="请输入 Markdown 内容..."
                  class="markdown-editor"
                />
              </div>
              <div v-if="previewMode === 'split'" class="preview-area">
                <div class="preview-header">
                  <el-icon><View /></el-icon> 实时预览
                </div>
                <div class="markdown-body preview-content" v-html="htmlContent"></div>
              </div>
            </div>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button @click="saveDraft">
            <el-icon><Document /></el-icon> 保存草稿
          </el-button>
          <el-button type="primary" @click="publishArticle">
            <el-icon><Upload /></el-icon> 发布文章
          </el-button>
          <el-button @click="goBack">
            <el-icon><Back /></el-icon> 返回
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, ElForm } from 'element-plus'
import { marked } from 'marked'
import { saveDraft as apiSaveDraft, updateArticle, publishArticle as apiPublish, getArticleDetail } from '../api/article'
import { getCategoryList } from '../api/category'
import { getTagList } from '../api/tag'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const categories = ref([])
const tags = ref([])
const previewMode = ref('edit')

const form = reactive({
  id: null,
  title: '',
  content: '',
  summary: '',
  categoryId: null,
  tagIds: [],
  author: 'admin',
  status: 0
})

const htmlContent = computed(() => {
  return marked.parse(form.content || '')
})

const isEdit = computed(() => !!route.params.id)

const togglePreview = () => {
  previewMode.value = previewMode.value === 'split' ? 'edit' : 'split'
}

const fetchCategories = async () => {
  const res = await getCategoryList()
  categories.value = res
}

const fetchTags = async () => {
  const res = await getTagList()
  tags.value = res
}

const fetchArticleDetail = async (id) => {
  const res = await getArticleDetail(id)
  form.id = res.id
  form.title = res.title
  form.content = res.content
  form.summary = res.summary || ''
  form.categoryId = res.categoryId
  form.author = res.author
  form.status = res.status
  form.tagIds = res.tags ? res.tags.map(t => t.id) : []
}

const saveDraft = async () => {
  if (!form.title) {
    ElMessage.warning('请输入文章标题')
    return
  }
  if (!form.content) {
    ElMessage.warning('请输入文章内容')
    return
  }

  try {
    if (isEdit.value) {
      await updateArticle(form)
      ElMessage.success('保存成功')
    } else {
      await apiSaveDraft(form)
      ElMessage.success('草稿保存成功')
      router.push('/articles')
    }
  } catch (e) {}
}

const publishArticle = async () => {
  if (!form.title) {
    ElMessage.warning('请输入文章标题')
    return
  }
  if (!form.content) {
    ElMessage.warning('请输入文章内容')
    return
  }

  ElMessageBox.confirm(
    '确定要发布这篇文章吗？发布后将公开可见。',
    '发布确认',
    {
      confirmButtonText: '确定发布',
      cancelButtonText: '取消',
      type: 'success'
    }
  ).then(async () => {
    try {
      if (isEdit.value) {
        form.status = 1
        await updateArticle(form)
        await apiPublish(form.id)
      } else {
        form.status = 1
        await apiSaveDraft(form)
      }
      ElMessage.success('发布成功')
      router.push('/articles')
    } catch (e) {}
  }).catch(() => {})
}

const goBack = () => {
  router.back()
}

onMounted(async () => {
  await Promise.all([fetchCategories(), fetchTags()])
  if (isEdit.value) {
    await fetchArticleDetail(route.params.id)
  }
})
</script>

<style scoped>
.article-edit {
  width: 100%;
}
.form-card {
  padding: 20px;
  width: 100%;
  box-sizing: border-box;
}
.form-card :deep(.el-card__body) {
  padding: 20px 0;
}
.form-card :deep(.el-form) {
  width: 100%;
  padding: 0 20px;
  box-sizing: border-box;
}
.form-card :deep(.el-form-item__content) {
  width: 100%;
}
.form-card :deep(.el-form-item) {
  width: 100%;
}
.content-form-item {
  width: 100%;
}
.content-form-item :deep(.el-form-item__content) {
  width: 100% !important;
}
.content-form-item :deep(.el-form-item__label) {
  padding: 0 20px 10px;
}
.editor-container {
  width: calc(100% + 40px);
  margin-left: -20px;
  margin-right: -20px;
  border-left: none;
  border-right: none;
  border-radius: 0;
  overflow: hidden;
  box-sizing: border-box;
}
.editor-toolbar {
  width: 100%;
  background: #f5f7fa;
  padding: 10px 15px;
  border-bottom: 1px solid #dcdfe6;
  display: flex;
  gap: 20px;
  box-sizing: border-box;
}
.editor-toolbar .tab {
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 4px;
  color: #606266;
  font-size: 14px;
}
.editor-toolbar .tab.active {
  background: #fff;
  color: #409eff;
  font-weight: 500;
}
.editor-wrapper {
  width: 100%;
  display: flex;
  background: #fff;
}
.editor-wrapper.split-view .editor-area {
  width: 50%;
  border-right: 1px solid #dcdfe6;
}
.editor-wrapper.split-view .preview-area {
  width: 50%;
}
.editor-area {
  width: 100%;
}
.editor-area :deep(.el-input),
.editor-area :deep(.el-textarea),
.markdown-editor :deep(textarea) {
  width: 100%;
}
.markdown-editor :deep(textarea) {
  width: 100% !important;
  font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, monospace;
  font-size: 14px;
  line-height: 1.6;
  padding: 15px;
  border: none;
  border-radius: 0;
  resize: none;
  min-height: 500px;
  box-sizing: border-box;
}
.preview-area {
  display: none;
  flex-direction: column;
  background: #fafafa;
}
.split-view .preview-area {
  display: flex;
}
.preview-header {
  padding: 10px 15px;
  background: #f5f7fa;
  border-bottom: 1px solid #dcdfe6;
  color: #606266;
  font-size: 14px;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 5px;
}
.preview-content {
  padding: 20px;
  overflow-y: auto;
  max-height: 500px;
  background: #fff;
}
</style>
