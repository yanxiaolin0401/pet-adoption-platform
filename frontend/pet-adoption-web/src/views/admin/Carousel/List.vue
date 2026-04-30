<template>
  <AdminLayout>
    <div class="admin-carousels-page">
      <div class="page-header">
        <h1>轮播图管理</h1>
        <el-button type="primary" @click="showAddDialog">
          <el-icon><Plus /></el-icon>
          添加轮播图
        </el-button>
      </div>

      <div class="carousels-list" v-loading="loading">
        <el-table :data="carousels" stripe style="width: 100%">
          <el-table-column label="预览" width="200">
            <template #default="{ row }">
              <img :src="getImageUrl(row.imageUrl)" :alt="row.title" class="carousel-thumb" />
            </template>
          </el-table-column>
          <el-table-column prop="title" label="标题" width="200" />
          <el-table-column prop="linkUrl" label="链接" width="250">
            <template #default="{ row }">
              <span class="link-text">{{ row.linkUrl || '无' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="sortOrder" label="排序" width="80" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'" size="small">
                {{ row.status === 'ACTIVE' ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" fixed="right" width="200">
            <template #default="{ row }">
              <el-button size="small" @click="showEditDialog(row)">编辑</el-button>
              <el-button
                size="small"
                :type="row.status === 'ACTIVE' ? 'warning' : 'success'"
                @click="toggleStatus(row)"
              >
                {{ row.status === 'ACTIVE' ? '禁用' : '启用' }}
              </el-button>
              <el-button size="small" type="danger" @click="deleteCarousel(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑轮播图' : '添加轮播图'" width="500px">
      <el-form :model="dialogForm" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="dialogForm.title" placeholder="请输入标题" />
        </el-form-item>

        <el-form-item label="图片">
          <el-upload
            class="image-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            accept="image/*"
          >
            <img v-if="dialogForm.imageUrl" :src="getImageUrl(dialogForm.imageUrl)" class="image-preview" />
            <div v-else class="upload-placeholder">
              <el-icon><Plus /></el-icon>
              <span>上传图片</span>
            </div>
          </el-upload>
        </el-form-item>

        <el-form-item label="链接">
          <el-input v-model="dialogForm.linkUrl" placeholder="点击跳转链接（可选）" />
        </el-form-item>

        <el-form-item label="排序">
          <el-input-number v-model="dialogForm.sortOrder" :min="0" :max="100" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </AdminLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import AdminLayout from '@/components/admin/AdminLayout.vue'
import { auth } from '@/utils/auth'
import { getImageUrl } from '@/utils/image'
import * as carouselApi from '@/api/carousel'

const loading = ref(false)
const submitting = ref(false)
const carousels = ref([])

const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)

const dialogForm = ref({
  title: '',
  imageUrl: '',
  linkUrl: '',
  sortOrder: 0
})

const uploadUrl = '/api/upload/image'
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${auth.getToken()}`
}))

const fetchCarousels = async () => {
  loading.value = true
  try {
    carousels.value = await carouselApi.getAllCarousels()
  } catch (error) {
    console.error('获取轮播图列表失败:', error)
  } finally {
    loading.value = false
  }
}

const showAddDialog = () => {
  isEdit.value = false
  editId.value = null
  dialogForm.value = {
    title: '',
    imageUrl: '',
    linkUrl: '',
    sortOrder: 0
  }
  dialogVisible.value = true
}

const showEditDialog = (item) => {
  isEdit.value = true
  editId.value = item.id
  dialogForm.value = {
    title: item.title,
    imageUrl: item.imageUrl,
    linkUrl: item.linkUrl || '',
    sortOrder: item.sortOrder
  }
  dialogVisible.value = true
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过10MB')
    return false
  }
  return true
}

const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    dialogForm.value.imageUrl = response.data.url
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

const submitForm = async () => {
  if (!dialogForm.value.title) {
    ElMessage.warning('请输入标题')
    return
  }
  if (!dialogForm.value.imageUrl) {
    ElMessage.warning('请上传图片')
    return
  }

  submitting.value = true
  try {
    if (isEdit.value) {
      await carouselApi.updateCarousel(editId.value, dialogForm.value)
      ElMessage.success('修改成功')
    } else {
      await carouselApi.createCarousel(dialogForm.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchCarousels()
  } catch (error) {
    console.error('操作失败:', error)
  } finally {
    submitting.value = false
  }
}

const toggleStatus = async (item) => {
  try {
    await carouselApi.toggleCarouselStatus(item.id)
    ElMessage.success(item.status === 'ACTIVE' ? '已禁用' : '已启用')
    fetchCarousels()
  } catch (error) {
    console.error('操作失败:', error)
  }
}

const deleteCarousel = async (item) => {
  try {
    await ElMessageBox.confirm(`确定要删除轮播图"${item.title}"吗？`, '确认删除', {
      type: 'warning'
    })
    await carouselApi.deleteCarousel(item.id)
    ElMessage.success('删除成功')
    fetchCarousels()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

onMounted(() => {
  fetchCarousels()
})
</script>

<style scoped>
.admin-carousels-page {
  max-width: 1200px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-xl);
}

.page-header h1 {
  color: var(--text-primary);
}

.carousel-thumb {
  width: 160px;
  height: 90px;
  object-fit: cover;
  border-radius: var(--radius-sm);
}

.link-text {
  color: var(--text-secondary);
  font-size: 13px;
}

.image-uploader :deep(.el-upload) {
  width: 100%;
  height: 150px;
  border: 2px dashed var(--border-color);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all 0.3s;
}

.image-uploader :deep(.el-upload:hover) {
  border-color: var(--primary-color);
}

.image-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: var(--radius-md);
}

.upload-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: var(--text-tertiary);
  gap: var(--space-sm);
}

.upload-placeholder .el-icon {
  font-size: 28px;
}
</style>