<template>
  <AdminLayout>
    <div class="system-tools-page">
      <h1 class="page-title">系统运维工具</h1>

      <!-- 操作日志 -->
      <el-card style="margin-bottom: var(--space-xl)">
        <template #header>
          <div class="card-header">
            <span>操作日志</span>
            <div>
              <el-button size="small" @click="fetchLogs">刷新</el-button>
              <el-button size="small" type="danger" @click="clearLogs">清空日志</el-button>
            </div>
          </div>
        </template>

        <div class="filter-bar">
          <el-select v-model="logFilter.module" placeholder="模块" clearable style="width: 120px" @change="fetchLogs">
            <el-option v-for="m in modules" :key="m" :label="m" :value="m" />
          </el-select>
          <el-select v-model="logFilter.action" placeholder="操作" clearable style="width: 120px" @change="fetchLogs">
            <el-option v-for="a in actions" :key="a" :label="a" :value="a" />
          </el-select>
        </div>

        <el-table :data="logs" stripe v-loading="logsLoading">
          <el-table-column prop="userName" label="操作人" width="100" />
          <el-table-column prop="module" label="模块" width="100" />
          <el-table-column prop="action" label="操作" width="80" />
          <el-table-column prop="description" label="描述" show-overflow-tooltip />
          <el-table-column prop="ipAddress" label="IP地址" width="130" />
          <el-table-column label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 'SUCCESS' ? 'success' : 'danger'" size="small">
                {{ row.status === 'SUCCESS' ? '成功' : '失败' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="时间" width="160">
            <template #default="{ row }">
              {{ formatTime(row.createdAt) }}
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination">
          <el-pagination
            v-model:current-page="logPage"
            :page-size="10"
            :total="logTotal"
            layout="total, prev, pager, next"
            @current-change="fetchLogs"
          />
        </div>
      </el-card>

      <!-- 数据库备份 -->
      <el-card>
        <template #header>
          <div class="card-header">
            <span>数据库备份</span>
            <el-button type="primary" size="small" @click="createBackup" :loading="backingUp">创建备份</el-button>
          </div>
        </template>

        <el-table :data="backups" stripe v-loading="backupsLoading">
          <el-table-column prop="fileName" label="文件名" />
          <el-table-column label="文件大小" width="120">
            <template #default="{ row }">
              {{ formatSize(row.fileSize) }}
            </template>
          </el-table-column>
          <el-table-column prop="operatorName" label="操作人" width="100" />
          <el-table-column label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 'SUCCESS' ? 'success' : 'danger'" size="small">
                {{ row.status === 'SUCCESS' ? '成功' : '失败' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="创建时间" width="160">
            <template #default="{ row }">
              {{ formatTime(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template #default="{ row }">
              <el-button size="small" @click="downloadBackup(row)" :disabled="row.status !== 'SUCCESS'">下载</el-button>
              <el-button size="small" type="danger" @click="deleteBackup(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination">
          <el-pagination
            v-model:current-page="backupPage"
            :page-size="10"
            :total="backupTotal"
            layout="total, prev, pager, next"
            @current-change="fetchBackups"
          />
        </div>
      </el-card>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AdminLayout from '@/components/admin/AdminLayout.vue'
import request from '@/api/request'

const logs = ref([])
const logsLoading = ref(false)
const logPage = ref(1)
const logTotal = ref(0)
const modules = ref([])
const actions = ref([])
const logFilter = ref({ module: '', action: '' })

const backups = ref([])
const backupsLoading = ref(false)
const backupPage = ref(1)
const backupTotal = ref(0)
const backingUp = ref(false)

const formatTime = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString('zh-CN')
}

const formatSize = (bytes) => {
  if (!bytes) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB']
  let i = 0
  while (bytes >= 1024 && i < units.length - 1) {
    bytes /= 1024
    i++
  }
  return bytes.toFixed(2) + ' ' + units[i]
}

const fetchLogs = async () => {
  logsLoading.value = true
  try {
    const params = { page: logPage.value, size: 10 }
    if (logFilter.value.module) params.module = logFilter.value.module
    if (logFilter.value.action) params.action = logFilter.value.action

    const result = await request.get('/admin/system/logs', { params })
    logs.value = result.content || []
    logTotal.value = result.totalElements || 0
  } catch (error) {
    console.error('获取日志失败:', error)
  } finally {
    logsLoading.value = false
  }
}

const fetchModulesAndActions = async () => {
  try {
    const [modulesRes, actionsRes] = await Promise.all([
      request.get('/admin/system/logs/modules'),
      request.get('/admin/system/logs/actions')
    ])
    modules.value = modulesRes || []
    actions.value = actionsRes || []
  } catch (error) {
    console.error('获取模块/操作列表失败:', error)
  }
}

const clearLogs = async () => {
  try {
    await ElMessageBox.confirm('确定清空所有操作日志吗？', '警告', { type: 'warning' })
    await request.delete('/admin/system/logs')
    ElMessage.success('日志已清空')
    fetchLogs()
  } catch (error) {
    if (error !== 'cancel') console.error(error)
  }
}

const fetchBackups = async () => {
  backupsLoading.value = true
  try {
    const result = await request.get('/admin/system/backups', { params: { page: backupPage.value, size: 10 } })
    backups.value = result.content || []
    backupTotal.value = result.totalElements || 0
  } catch (error) {
    console.error('获取备份列表失败:', error)
  } finally {
    backupsLoading.value = false
  }
}

const createBackup = async () => {
  backingUp.value = true
  try {
    await request.post('/admin/system/backups')
    ElMessage.success('备份创建成功')
    fetchBackups()
  } catch (error) {
    ElMessage.error('备份创建失败')
    console.error(error)
  } finally {
    backingUp.value = false
  }
}

const downloadBackup = (backup) => {
  window.open(`/api/admin/system/backups/${backup.id}/download`, '_blank')
}

const deleteBackup = async (backup) => {
  try {
    await ElMessageBox.confirm(`确定删除备份"${backup.fileName}"吗？`, '提示', { type: 'warning' })
    await request.delete(`/admin/system/backups/${backup.id}`)
    ElMessage.success('删除成功')
    fetchBackups()
  } catch (error) {
    if (error !== 'cancel') console.error(error)
  }
}

onMounted(() => {
  fetchLogs()
  fetchModulesAndActions()
  fetchBackups()
})
</script>

<style scoped>
.system-tools-page { max-width: 1200px; }
.page-title { color: var(--text-primary); margin-bottom: var(--space-xl); }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.filter-bar { display: flex; gap: var(--space-md); margin-bottom: var(--space-lg); }
.pagination { display: flex; justify-content: center; margin-top: var(--space-lg); }
</style>
