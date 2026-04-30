<!--
  宠物列表页面
  展示可领养宠物列表，支持筛选和搜索

  @author sunhui
  @since 1.0.0
-->
<template>
  <div class="pet-list-page">
    <div class="container">
      <div class="page-header">
        <h1 class="page-title">宠物领养</h1>
        <p class="page-desc">找到你的新家庭成员</p>

        <div class="filters">
          <el-input
            v-model="filters.keyword"
            placeholder="搜索名称/品种/性格"
            clearable
            @change="handleSearch"
            class="filter-item"
          >
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>

          <el-select v-model="filters.species" placeholder="物种" clearable @change="handleSearch" class="filter-item">
            <el-option label="全部" value="" />
            <el-option label="猫咪" value="CAT" />
            <el-option label="狗狗" value="DOG" />
            <el-option label="其他" value="OTHER" />
          </el-select>

          <el-select v-model="filters.healthStatus" placeholder="健康状态" clearable @change="handleSearch" class="filter-item">
            <el-option label="全部" value="" />
            <el-option label="健康" value="HEALTHY" />
            <el-option label="康复中" value="RECOVERING" />
            <el-option label="慢性病" value="CHRONIC" />
          </el-select>

          <el-select v-model="filters.adoptionStatus" placeholder="领养状态" clearable @change="handleSearch" class="filter-item">
            <el-option label="全部" value="" />
            <el-option label="待领养" value="AVAILABLE" />
            <el-option label="已领养" value="ADOPTED" />
            <el-option label="审核中" value="PENDING" />
          </el-select>

          <el-select v-model="filters.gender" placeholder="性别" clearable @change="handleSearch" class="filter-item">
            <el-option label="全部" value="" />
            <el-option label="公" value="MALE" />
            <el-option label="母" value="FEMALE" />
          </el-select>

          <el-input
            v-model="filters.breed"
            placeholder="品种（模糊搜索）"
            clearable
            @change="handleSearch"
            class="filter-item"
          />

          <el-input-number v-model="filters.minAge" :min="0" :max="240" @change="handleSearch" class="filter-age" placeholder="最小年龄" />
          <span class="age-sep">-</span>
          <el-input-number v-model="filters.maxAge" :min="0" :max="240" @change="handleSearch" class="filter-age" placeholder="最大年龄" />

          <el-button plain @click="resetFilters">重置</el-button>
        </div>
      </div>

      <div v-if="petStats" class="stats-cards">
        <div class="stat-item"><div class="stat-label">总数</div><div class="stat-value">{{ petStats.totalPets }}</div></div>
        <div class="stat-item stat-highlight"><div class="stat-label">待领养</div><div class="stat-value">{{ petStats.availablePets }}</div></div>
        <div class="stat-item"><div class="stat-label">已领养</div><div class="stat-value">{{ petStats.adoptedPets }}</div></div>
        <div class="stat-item"><div class="stat-label">审核中</div><div class="stat-value">{{ petStats.pendingPets }}</div></div>
      </div>

      <div class="pet-grid" v-loading="loading">
        <div v-if="pets.length === 0 && !loading" class="empty-state">
          <p>暂无符合条件的宠物</p>
        </div>
        <PetCard v-for="pet in pets" :key="pet.id" :pet="pet" />
      </div>

      <div class="pagination" v-if="page.total > 1">
        <el-pagination
          v-model:current-page="page.current"
          v-model:page-size="page.size"
          :total="page.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import PetCard from '@/components/business/PetCard.vue'
import * as petApi from '@/api/pet'

const loading = ref(false)
const pets = ref([])
const petStats = ref({
  totalPets: 0,
  availablePets: 0,
  adoptedPets: 0,
  pendingPets: 0,
  catCount: 0,
  dogCount: 0,
  otherCount: 0
})

const filters = ref({
  keyword: '',
  species: '',
  healthStatus: '',
  adoptionStatus: 'AVAILABLE',
  gender: '',
  breed: '',
  minAge: null,
  maxAge: null
})

const page = ref({
  current: 1,
  size: 10,
  total: 0
})

const buildParams = () => {
  const params = { page: page.value.current, size: page.value.size }
  Object.entries(filters.value).forEach(([key, value]) => {
    if (value !== '' && value !== null && value !== undefined) {
      params[key] = value
    }
  })
  return params
}

const fetchPets = async () => {
  if (
    filters.value.minAge !== null &&
    filters.value.maxAge !== null &&
    filters.value.minAge > filters.value.maxAge
  ) {
    ElMessage.warning('最小年龄不能大于最大年龄')
    return
  }

  loading.value = true
  try {
    const result = await petApi.getPetList(buildParams())
    pets.value = result.content || []
    page.value.total = result.totalElements || 0
  } finally {
    loading.value = false
  }
}

const fetchStats = async () => {
  petStats.value = await petApi.getPetStats()
}

const handleSearch = () => {
  page.value.current = 1
  fetchPets()
}

const resetFilters = () => {
  filters.value = {
    keyword: '',
    species: '',
    healthStatus: '',
    adoptionStatus: 'AVAILABLE',
    gender: '',
    breed: '',
    minAge: null,
    maxAge: null
  }
  page.value.current = 1
  fetchPets()
}

const handlePageChange = () => {
  fetchPets()
}

onMounted(async () => {
  await Promise.all([fetchPets(), fetchStats()])
})
</script>

<style scoped>
.pet-list-page { padding: var(--space-lg); min-height: 100vh; }
.page-header { margin-bottom: var(--space-xl); text-align: center; }
.page-title { color: var(--primary-color); font-size: 32px; margin-bottom: var(--space-sm); }
.page-desc { color: var(--text-secondary); font-size: 14px; }
.filters { display: flex; gap: var(--space-sm); justify-content: center; flex-wrap: wrap; margin-top: var(--space-lg); }
.filter-item { width: 180px; }
.filter-age { width: 130px; }
.age-sep { line-height: 32px; color: var(--text-secondary); }
.stats-cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: var(--space-md); margin: var(--space-xl); }
.stat-item { background: #fff; padding: var(--space-lg); border-radius: var(--radius-lg); text-align: center; box-shadow: var(--shadow-sm); }
.stat-highlight { background: var(--primary-color); color: #fff; }
.stat-label { font-size: 12px; opacity: 0.8; margin-bottom: var(--space-xs); }
.stat-value { font-size: 28px; font-weight: 700; }
.pet-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: var(--space-lg); margin-bottom: var(--space-xl); min-height: 400px; }
.empty-state { grid-column: 1 / -1; text-align: center; padding: var(--space-2xl); color: var(--text-tertiary); }
.pagination { display: flex; justify-content: center; padding: var(--space-xl) 0; }
</style>