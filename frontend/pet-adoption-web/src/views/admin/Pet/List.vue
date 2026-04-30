<!--
  管理后台宠物列表
  提供宠物的增删改查功能

  @author sunhui
  @since 1.0.0
-->
<template>
  <AdminLayout>
    <div class="admin-pets-page">
      <div class="page-header">
        <h1>宠物管理</h1>
        <router-link to="/admin/pets/add">
          <el-button type="primary">
            <el-icon><Plus /></el-icon>
            添加宠物
          </el-button>
        </router-link>
      </div>

      <div class="filter-bar">
        <el-select v-model="filters.species" placeholder="物种" clearable @change="fetchPets">
          <el-option value="CAT" label="猫咪" />
          <el-option value="DOG" label="狗狗" />
          <el-option value="OTHER" label="其他" />
        </el-select>
        <el-select v-model="filters.adoptionStatus" placeholder="领养状态" clearable @change="fetchPets">
          <el-option value="AVAILABLE" label="可领养" />
          <el-option value="ADOPTED" label="已领养" />
          <el-option value="PENDING" label="审核中" />
        </el-select>
        <el-input
          v-model="filters.keyword"
          placeholder="搜索宠物名称..."
          clearable
          style="width: 200px"
          @keyup.enter="fetchPets"
        />
      </div>

      <div class="pets-table" v-loading="loading">
        <el-table :data="pets" stripe style="width: 100%">
          <el-table-column label="宠物" width="200">
            <template #default="{ row }">
              <div class="pet-cell">
                <img :src="getImageUrl(row.coverImageUrl)" :alt="row.name" class="pet-thumb" />
                <div>
                  <p class="pet-name">{{ row.name }}</p>
                  <p class="pet-breed">{{ row.breed }}</p>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="物种" width="80">
            <template #default="{ row }">
              {{ speciesText(row.species) }}
            </template>
          </el-table-column>
          <el-table-column label="性别" width="80">
            <template #default="{ row }">
              {{ genderText(row.gender) }}
            </template>
          </el-table-column>
          <el-table-column label="年龄" width="100">
            <template #default="{ row }">
              {{ row.age }}个月
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="statusType(row.adoptionStatus)" size="small">
                {{ statusText(row.adoptionStatus) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="浏览量" width="80">
            <template #default="{ row }">
              {{ row.viewCount || 0 }}
            </template>
          </el-table-column>
          <el-table-column label="创建时间" width="160">
            <template #default="{ row }">
              {{ formatTime(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" fixed="right" width="150">
            <template #default="{ row }">
              <el-button size="small" @click="editPet(row)">编辑</el-button>
              <el-button size="small" type="danger" @click="deletePet(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="totalElements"
          layout="total, prev, pager, next"
          @current-change="fetchPets"
        />
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import AdminLayout from '@/components/admin/AdminLayout.vue'
import { getImageUrl } from '@/utils/image'
import * as petApi from '@/api/pet'

const router = useRouter()

const loading = ref(false)
const pets = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const totalElements = ref(0)

const filters = ref({
  species: '',
  adoptionStatus: '',
  keyword: ''
})

const speciesText = (species) => {
  const map = { CAT: '猫咪', DOG: '狗狗', OTHER: '其他' }
  return map[species] || species
}

const genderText = (gender) => {
  const map = { MALE: '弟弟', FEMALE: '妹妹' }
  return map[gender] || gender
}

const statusText = (status) => {
  const map = { AVAILABLE: '可领养', ADOPTED: '已领养', PENDING: '审核中' }
  return map[status] || status
}

const statusType = (status) => {
  const map = { AVAILABLE: 'success', ADOPTED: 'info', PENDING: 'warning' }
  return map[status] || 'info'
}

const formatTime = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN')
}

const fetchPets = async () => {
  loading.value = true
  try {
    const result = await petApi.getPetList({
      page: currentPage.value,
      size: pageSize.value,
      species: filters.value.species || undefined,
      adoptionStatus: filters.value.adoptionStatus || undefined,
      keyword: filters.value.keyword || undefined
    })
    pets.value = result.content || []
    totalElements.value = result.totalElements || 0
  } catch (error) {
    console.error('获取宠物列表失败:', error)
  } finally {
    loading.value = false
  }
}

const editPet = (pet) => {
  router.push(`/admin/pets/edit/${pet.id}`)
}

const deletePet = async (pet) => {
  try {
    await ElMessageBox.confirm(`确定要删除宠物"${pet.name}"吗？`, '确认删除', {
      type: 'warning'
    })
    await petApi.deletePet(pet.id)
    ElMessage.success('删除成功')
    fetchPets()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

onMounted(() => {
  fetchPets()
})
</script>

<style scoped>
.admin-pets-page {
  max-width: 1400px;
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

.filter-bar {
  display: flex;
  gap: var(--space-md);
  margin-bottom: var(--space-lg);
  flex-wrap: wrap;
}

.pet-cell {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.pet-thumb {
  width: 50px;
  height: 50px;
  object-fit: cover;
  border-radius: var(--radius-sm);
}

.pet-name {
  font-weight: 500;
  color: var(--text-primary);
}

.pet-breed {
  font-size: 12px;
  color: var(--text-tertiary);
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: var(--space-lg);
}
</style>
