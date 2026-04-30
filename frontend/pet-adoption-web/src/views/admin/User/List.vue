<template>
  <AdminLayout>
    <div class="user-management-page">
      <h1>用户管理</h1>

      <!-- 搜索筛选 -->
      <div class="filter-bar">
        <el-select v-model="filterRole" placeholder="角色" clearable style="width: 120px">
          <el-option label="用户" value="USER" />
          <el-option label="管理员" value="ADMIN" />
        </el-select>
        <el-select v-model="filterStatus" placeholder="状态" clearable style="width: 120px">
          <el-option label="正常" value="ACTIVE" />
          <el-option label="禁用" value="DISABLED" />
        </el-select>
        <el-input v-model="keyword" placeholder="搜索用户名/昵称" style="width: 200px" @keyup.enter="fetchUsers" />
        <el-button type="primary" @click="fetchUsers">搜索</el-button>
      </div>

      <!-- 用户列表 -->
      <el-table :data="users" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="头像" width="80">
          <template #default="{ row }">
            <el-avatar :size="40" :src="row.avatarUrl">
              {{ row.nickname?.charAt(0) || row.username?.charAt(0) }}
            </el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'primary'" size="small">
              {{ row.role === 'ADMIN' ? '管理员' : '用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'" size="small">
              {{ row.status === 'ACTIVE' ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="260">
          <template #default="{ row }">
            <el-button
              size="small"
              :type="row.status === 'ACTIVE' ? 'warning' : 'success'"
              @click="toggleStatus(row)"
            >
              {{ row.status === 'ACTIVE' ? '禁用' : '启用' }}
            </el-button>
            <el-button size="small" type="primary" @click="openMessageDialog(row)">私信</el-button>
            <el-button size="small" @click="resetPassword(row)">重置密码</el-button>
            <el-button size="small" type="danger" @click="deleteUser(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="totalElements"
          layout="total, prev, pager, next"
          @current-change="fetchUsers"
        />
      </div>
    </div>

    <!-- 私信对话框 -->
    <el-dialog v-model="messageDialogVisible" title="发送私信" width="450px">
      <el-form :model="messageForm" label-width="80px">
        <el-form-item label="接收用户">
          <el-input :value="selectedUser?.nickname || selectedUser?.username" disabled />
        </el-form-item>
        <el-form-item label="消息内容" required>
          <el-input
            v-model="messageForm.content"
            type="textarea"
            :rows="4"
            placeholder="请输入私信内容..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="messageDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="sendMessage" :loading="sending">发送</el-button>
      </template>
    </el-dialog>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AdminLayout from '@/components/admin/AdminLayout.vue'
import * as userApi from '@/api/user'
import * as messageApi from '@/api/message'

const loading = ref(false)
const users = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const totalElements = ref(0)

const filterRole = ref('')
const filterStatus = ref('')
const keyword = ref('')

// 私信相关
const messageDialogVisible = ref(false)
const selectedUser = ref(null)
const messageForm = ref({ content: '' })
const sending = ref(false)

const formatTime = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString('zh-CN')
}

const fetchUsers = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      keyword: keyword.value?.trim()
    }
    if (filterRole.value) params.role = filterRole.value
    if (filterStatus.value) params.status = filterStatus.value

    const result = await userApi.getUserList(params)
    users.value = result.content || []
    totalElements.value = result.totalElements || 0
  } catch (error) {
    console.error('获取用户列表失败:', error)
  } finally {
    loading.value = false
  }
}

const toggleStatus = async (user) => {
  const newStatus = user.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  const action = newStatus === 'DISABLED' ? '禁用' : '启用'
  try {
    await ElMessageBox.confirm(`确定${action}用户"${user.nickname || user.username}"吗？`, '提示', { type: 'warning' })
    await userApi.updateUserStatus(user.id, newStatus)
    user.status = newStatus
    ElMessage.success(`${action}成功`)
  } catch (error) {
    if (error !== 'cancel') console.error(error)
  }
}

const resetPassword = async (user) => {
  try {
    await ElMessageBox.confirm(`确定重置用户"${user.nickname || user.username}"的密码吗？`, '提示', { type: 'warning' })
    await userApi.resetPassword(user.id)
    ElMessage.success('密码已重置为默认值')
  } catch (error) {
    if (error !== 'cancel') console.error(error)
  }
}

const deleteUser = async (user) => {
  try {
    await ElMessageBox.confirm(`确定删除用户"${user.nickname || user.username}"吗？此操作不可恢复！`, '警告', { type: 'danger' })
    await userApi.deleteUser(user.id)
    users.value = users.value.filter(u => u.id !== user.id)
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel') console.error(error)
  }
}

const openMessageDialog = (user) => {
  selectedUser.value = user
  messageForm.value.content = ''
  messageDialogVisible.value = true
}

const sendMessage = async () => {
  if (!messageForm.value.content.trim()) {
    ElMessage.warning('请输入消息内容')
    return
  }
  sending.value = true
  try {
    await messageApi.sendMessage({
      receiverId: selectedUser.value.id,
      content: messageForm.value.content.trim()
    })
    ElMessage.success('私信发送成功')
    messageDialogVisible.value = false
    messageForm.value.content = ''
  } catch (error) {
    ElMessage.error('发送失败')
    console.error(error)
  } finally {
    sending.value = false
  }
}

onMounted(() => {
  fetchUsers()
})
</script>

<style scoped>
.user-management-page {
  max-width: 1200px;
}

.user-management-page h1 {
  color: var(--text-primary);
  margin-bottom: var(--space-xl);
}

.filter-bar {
  display: flex;
  gap: var(--space-md);
  margin-bottom: var(--space-lg);
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: var(--space-lg);
}
</style>
