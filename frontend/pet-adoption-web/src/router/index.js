/**
 * 路由配置文件
 * 定义所有页面路由和权限控制
 *
 * @author sunhui
 * @since 1.0.0
 */
import { createRouter, createWebHistory } from 'vue-router'
import { auth } from '@/utils/auth'
import { ElMessage } from 'element-plus'

/**
 * 路由配置
 * meta.requiresAuth - 需要登录
 * meta.requiresAdmin - 需要管理员权限
 */
const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/login',
    component: () => import('@/views/user/Login.vue')
  },
  {
    path: '/register',
    component: () => import('@/views/user/Register.vue')
  },
  {
    path: '/home',
    component: () => import('@/views/user/Home/Index.vue')
  },
  {
    path: '/pets',
    component: () => import('@/views/user/Pet/List.vue')
  },
  {
    path: '/pets/:id',
    component: () => import('@/views/user/Pet/Detail.vue')
  },
  {
    path: '/adoptions/apply/:petId',
    component: () => import('@/views/user/Adoption/Apply.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/adoptions/my',
    component: () => import('@/views/user/Adoption/MyAdoptions.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/articles',
    component: () => import('@/views/user/Article/List.vue')
  },
  {
    path: '/articles/:id',
    component: () => import('@/views/user/Article/Detail.vue')
  },
  {
    path: '/forum',
    component: () => import('@/views/user/Forum/List.vue')
  },
  {
    path: '/forum/:id',
    component: () => import('@/views/user/Forum/Detail.vue')
  },
  {
    path: '/notifications',
    component: () => import('@/views/user/Notification/List.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/consultation',
    component: () => import('@/views/user/Consultation/Index.vue'),
    meta: { requiresAuth: true }
  },

  // 个人中心路由
  {
    path: '/profile',
    component: () => import('@/views/user/Profile/Index.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/profile/favorites',
    component: () => import('@/views/user/Profile/Favorites.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/profile/posts',
    component: () => import('@/views/user/Profile/Posts.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/profile/complaint',
    component: () => import('@/views/user/Profile/Complaint.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/profile/preference',
    component: () => import('@/views/user/Profile/Preference.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/messages',
    component: () => import('@/views/user/Message/List.vue'),
    meta: { requiresAuth: true }
  },

  // 发帖路由
  {
    path: '/forum/create',
    component: () => import('@/views/user/Forum/Create.vue'),
    meta: { requiresAuth: true }
  },

  // 管理后台路由（需要管理员权限）
  {
    path: '/admin',
    redirect: '/admin/dashboard',
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/dashboard',
    component: () => import('@/views/admin/Dashboard/Index.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/pets',
    component: () => import('@/views/admin/Pet/List.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/pets/add',
    component: () => import('@/views/admin/Pet/Edit.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/pets/edit/:id',
    component: () => import('@/views/admin/Pet/Edit.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/adoptions',
    component: () => import('@/views/admin/Adoption/List.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/articles',
    component: () => import('@/views/admin/Article/List.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/articles/add',
    component: () => import('@/views/admin/Article/Edit.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/articles/edit/:id',
    component: () => import('@/views/admin/Article/Edit.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/carousels',
    component: () => import('@/views/admin/Carousel/List.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/posts',
    component: () => import('@/views/admin/Post/List.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/consultations',
    component: () => import('@/views/admin/Consultation/List.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/complaints',
    component: () => import('@/views/admin/Complaint/List.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/users',
    component: () => import('@/views/admin/User/List.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/system',
    component: () => import('@/views/admin/System/Tools.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },

  // 404页面
  {
    path: '/:pathMatch(.*)*',
    redirect: '/home'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 需要登录的路由
  if (to.meta.requiresAuth && !auth.isLogin()) {
    next('/login?redirect=' + to.fullPath)
  }
  // 需要管理员权限的路由
  else if (to.meta.requiresAdmin && !auth.isAdmin()) {
    ElMessage.error('需要管理员权限')
    next('/home')
  }
  else {
    next()
  }
})

export default router
