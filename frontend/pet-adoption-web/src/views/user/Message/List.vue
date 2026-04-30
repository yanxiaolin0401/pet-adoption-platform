<template>
  <div class="messages-page">
    <div class="container">
      <div class="profile-layout">
        <!-- 左侧菜单 -->
        <aside class="profile-sidebar">
          <div class="user-card">
            <el-avatar :size="80" :src="userInfo.avatarUrl">
              {{ userInfo.nickname?.charAt(0) || '用' }}
            </el-avatar>
            <h3>{{ userInfo.nickname || '用户' }}</h3>
            <p class="user-role">{{ userInfo.role === 'ADMIN' ? '管理员' : '普通用户' }}</p>
          </div>
          <el-menu :default-active="activeMenu" router>
            <el-menu-item index="/profile"><el-icon><User /></el-icon><span>个人信息</span></el-menu-item>
            <el-menu-item index="/adoptions/my"><el-icon><Document /></el-icon><span>我的领养</span></el-menu-item>
            <el-menu-item index="/profile/favorites"><el-icon><Star /></el-icon><span>我的收藏</span></el-menu-item>
            <el-menu-item index="/profile/posts"><el-icon><EditPen /></el-icon><span>我的帖子</span></el-menu-item>
            <el-menu-item index="/profile/preference"><el-icon><Setting /></el-icon><span>领养偏好</span></el-menu-item>
            <el-menu-item index="/messages"><el-icon><ChatDotRound /></el-icon><span>私信</span></el-menu-item>
            <el-menu-item index="/notifications"><el-icon><Bell /></el-icon><span>消息通知</span></el-menu-item>
            <el-menu-item index="/consultation"><el-icon><ChatLineRound /></el-icon><span>在线咨询</span></el-menu-item>
            <el-menu-item index="/profile/complaint"><el-icon><Warning /></el-icon><span>投诉反馈</span></el-menu-item>
          </el-menu>
        </aside>

        <!-- 右侧内容 -->
        <main class="profile-content">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>私信</span>
                <el-badge :value="unreadCount" :hidden="unreadCount === 0">
                  <el-button size="small" @click="fetchConversations">刷新</el-button>
                </el-badge>
              </div>
            </template>

            <div class="messages-container" v-loading="loading">
              <!-- 聊天列表 -->
              <div class="conversation-list" v-if="!currentChatUserId">
                <el-empty v-if="conversations.length === 0" description="暂无私信" />
                <div v-else class="conversation-items">
                  <div
                    v-for="conv in conversations"
                    :key="conv.userId"
                    class="conversation-item"
                    @click="openChat(conv)"
                  >
                    <el-avatar :size="48" :src="conv.userAvatar">
                      {{ conv.userName?.charAt(0) || '用' }}
                    </el-avatar>
                    <div class="conv-info">
                      <div class="conv-header">
                        <span class="conv-name">{{ conv.userName }}</span>
                        <span class="conv-time">{{ formatTime(conv.lastTime) }}</span>
                      </div>
                      <p class="conv-preview">{{ conv.lastMessage }}</p>
                    </div>
                    <el-badge v-if="conv.unreadCount > 0" :value="conv.unreadCount" class="unread-badge" />
                  </div>
                </div>
              </div>

              <!-- 聊天详情 -->
              <div class="chat-detail" v-else>
                <div class="chat-header">
                  <el-button link @click="closeChat">← 返回</el-button>
                  <span class="chat-title">与 {{ currentChatUser?.userName }} 的对话</span>
                </div>

                <div class="chat-messages" ref="messagesContainer">
                  <div
                    v-for="msg in messages"
                    :key="msg.id"
                    class="message-item"
                    :class="{ 'is-mine': msg.senderId === userInfo.id }"
                  >
                    <el-avatar v-if="msg.senderId !== userInfo.id" :size="36" :src="msg.senderAvatar">
                      {{ msg.senderName?.charAt(0) }}
                    </el-avatar>
                    <div class="message-bubble">
                      <p>{{ msg.content }}</p>
                      <span class="message-time">{{ formatTime(msg.createdAt) }}</span>
                    </div>
                    <el-avatar v-if="msg.senderId === userInfo.id" :size="36" :src="userInfo.avatarUrl">
                      {{ userInfo.nickname?.charAt(0) }}
                    </el-avatar>
                  </div>
                  <el-empty v-if="messages.length === 0" description="暂无消息" />
                </div>

                <div class="chat-input">
                  <el-input
                    v-model="newMessage"
                    placeholder="输入消息..."
                    @keyup.enter="sendMessage"
                  >
                    <template #append>
                      <el-button type="primary" @click="sendMessage" :disabled="!newMessage.trim()">发送</el-button>
                    </template>
                  </el-input>
                </div>
              </div>
            </div>
          </el-card>
        </main>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Document, Star, EditPen, Bell, ChatDotRound, ChatLineRound, Warning, Setting } from '@element-plus/icons-vue'
import * as messageApi from '@/api/message'

const route = useRoute()
const userInfo = ref({})
const activeMenu = computed(() => route.path)

const loading = ref(false)
const conversations = ref([])
const messages = ref([])
const unreadCount = ref(0)
const currentChatUserId = ref(null)
const currentChatUser = ref(null)
const newMessage = ref('')
const messagesContainer = ref(null)

const formatTime = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  const now = new Date()
  const diff = now - date
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))

  if (days === 0) {
    const hours = Math.floor(diff / (1000 * 60 * 60))
    if (hours === 0) {
      const minutes = Math.floor(diff / (1000 * 60))
      return minutes <= 1 ? '刚刚' : `${minutes}分钟前`
    }
    return `${hours}小时前`
  } else if (days < 7) {
    return `${days}天前`
  }
  return date.toLocaleDateString('zh-CN')
}

const fetchConversations = async () => {
  loading.value = true
  try {
    conversations.value = await messageApi.getConversations()
  } catch (error) {
    console.error('获取聊天列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchUnreadCount = async () => {
  try {
    unreadCount.value = await messageApi.getUnreadCount()
  } catch (error) {
    console.error('获取未读数失败:', error)
  }
}

const openChat = async (conv) => {
  currentChatUserId.value = conv.userId
  currentChatUser.value = conv
  await fetchMessages()
}

const closeChat = () => {
  currentChatUserId.value = null
  currentChatUser.value = null
  messages.value = []
  fetchConversations()
  fetchUnreadCount()
}

const fetchMessages = async () => {
  if (!currentChatUserId.value) return
  try {
    messages.value = await messageApi.getConversation(currentChatUserId.value)
    await nextTick()
    scrollToBottom()
  } catch (error) {
    console.error('获取消息失败:', error)
  }
}

const sendMessage = async () => {
  if (!newMessage.value.trim() || !currentChatUserId.value) return

  try {
    await messageApi.sendMessage({
      receiverId: currentChatUserId.value,
      content: newMessage.value.trim()
    })
    newMessage.value = ''
    await fetchMessages()
  } catch (error) {
    ElMessage.error('发送失败')
  }
}

const scrollToBottom = () => {
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

onMounted(() => {
  const user = localStorage.getItem('user')
  if (user) {
    userInfo.value = JSON.parse(user)
  }
  fetchConversations()
  fetchUnreadCount()
})
</script>

<style scoped>
.messages-page { min-height: calc(100vh - 60px); background: var(--bg-color); padding: var(--space-xl) 0; }
.profile-layout { display: flex; gap: var(--space-xl); }
.profile-sidebar { width: 240px; flex-shrink: 0; }
.user-card { background: white; border-radius: var(--radius-lg); padding: var(--space-xl); text-align: center; margin-bottom: var(--space-md); box-shadow: var(--shadow-sm); }
.user-card h3 { margin: var(--space-md) 0 var(--space-sm); color: var(--text-primary); }
.user-role { color: var(--text-tertiary); font-size: 14px; }
.profile-content { flex: 1; min-width: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.messages-container { min-height: 400px; }
.conversation-items { display: flex; flex-direction: column; }
.conversation-item { display: flex; align-items: center; gap: var(--space-md); padding: var(--space-md); cursor: pointer; border-radius: var(--radius-md); transition: background 0.3s; }
.conversation-item:hover { background: var(--bg-color); }
.conv-info { flex: 1; min-width: 0; }
.conv-header { display: flex; justify-content: space-between; margin-bottom: 4px; }
.conv-name { font-weight: 500; color: var(--text-primary); }
.conv-time { font-size: 12px; color: var(--text-tertiary); }
.conv-preview { font-size: 14px; color: var(--text-secondary); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.unread-badge { margin-left: var(--space-sm); }
.chat-header { display: flex; align-items: center; gap: var(--space-md); padding-bottom: var(--space-md); border-bottom: 1px solid var(--border-light); margin-bottom: var(--space-md); }
.chat-title { font-weight: 500; color: var(--text-primary); }
.chat-messages { height: 350px; overflow-y: auto; padding: var(--space-md); background: var(--bg-color); border-radius: var(--radius-md); margin-bottom: var(--space-md); }
.message-item { display: flex; gap: var(--space-sm); margin-bottom: var(--space-md); }
.message-item.is-mine { flex-direction: row-reverse; }
.message-bubble { max-width: 70%; padding: var(--space-sm) var(--space-md); background: white; border-radius: var(--radius-md); box-shadow: var(--shadow-sm); }
.message-item.is-mine .message-bubble { background: var(--primary-color); color: white; }
.message-bubble p { margin: 0; line-height: 1.5; }
.message-time { font-size: 11px; color: var(--text-tertiary); display: block; margin-top: 4px; }
.message-item.is-mine .message-time { color: rgba(255,255,255,0.7); }
.chat-input { margin-top: var(--space-md); }
@media (max-width: 768px) { .profile-layout { flex-direction: column; } .profile-sidebar { width: 100%; } }
</style>
