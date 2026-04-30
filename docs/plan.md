# 流浪猫狗救援救助管理平台 - 项目计划与进度

## 一、项目背景

本项目是毕业设计作品，旨在解决流浪猫狗救助工作中信息管理混乱、流程不规范、数据统计困难等问题。采用前后端分离架构，构建标准化、一体化、可视化的救助管理平台。

### 项目目标
- 保障系统功能完整
- 简化技术栈，降低复杂度
- 安装更少的软件工具
- 快速完成项目开发

---

## 二、技术架构设计

### 2.1 前端技术栈

| 组件 | 选择 | 说明 |
|------|------|------|
| 核心框架 | Vue 3.4.x | 现代响应式框架 |
| 构建工具 | Vite 5.x | 比Webpack快10倍 |
| UI组件库 | Element Plus | 节省大量开发时间 |
| 路由 | Vue Router 4.x | 页面导航 |
| HTTP库 | Axios | API调用 |
| 数据可视化 | ECharts | 图表展示 |
| 样式方案 | CSS变量 | 原生CSS，无需SCSS |

### 2.2 后端技术栈

| 组件 | 选择 | 说明 |
|------|------|------|
| 核心框架 | Spring Boot 3.2.x | 快速开发 |
| 数据库 | MySQL 8.0 | 数据持久化 |
| ORM | Spring Data JPA | 简化数据库操作 |
| 安全认证 | 自定义JWT | 不使用Spring Security |
| 参数校验 | Jakarta Validation | 数据验证 |

### 2.3 架构亮点

1. **极简JWT认证**：手动实现拦截器，省去Spring Security的复杂配置
2. **无状态管理**：使用localStorage替代Pinia
3. **CSS变量**：原生CSS替代SCSS预处理器
4. **统一响应**：Result类封装所有API响应

---

## 三、数据库设计

### 3.1 核心数据表（16张）

| 序号 | 表名 | 说明 |
|------|------|------|
| 1 | users | 用户表 |
| 2 | pets | 宠物表 |
| 3 | pet_images | 宠物图片表 |
| 4 | adoption_applications | 领养申请表 |
| 5 | articles | 资讯文章表 |
| 6 | carousels | 轮播图表 |
| 7 | posts | 论坛帖子表 |
| 8 | comments | 评论表 |
| 9 | likes | 点赞表 |
| 10 | user_favorites | 用户收藏表 |
| 11 | private_messages | 私信表 |
| 12 | notifications | 通知表 |
| 13 | consultations | 咨询表 |
| 14 | complaints | 投诉表 |
| 15 | database_backups | 数据库备份记录表 |
| 16 | operation_logs | 操作日志表 |

---

## 四、开发进度

### 第1周：项目初始化 + 数据库 ✅
**后端**
- [x] 创建Spring Boot项目
- [x] 配置Maven依赖
- [x] 创建核心实体类
- [x] 创建数据库表
- [x] 配置application.yml

**前端**
- [x] 创建Vite项目
- [x] 安装Element Plus
- [x] 配置路由
- [x] 创建基础布局（Navbar, Footer）

### 第2周：用户认证 + 宠物CRUD ✅
**后端**
- [x] 实现JWT工具类
- [x] 实现登录/注册/登出接口
- [x] 实现宠物CRUD接口
- [x] 实现图片上传接口

**前端**
- [x] 实现登录/注册页面
- [x] 实现宠物列表页
- [x] 实现宠物详情页
- [x] 实现后台宠物管理页面

### 第3周：领养申请流程 ✅
**后端**
- [x] 创建领养申请实体
- [x] 实现申请提交接口
- [x] 实现管理员审批接口
- [x] 实现申请查询接口

**前端**
- [x] 实现领养申请表单
- [x] 实现我的领养列表
- [x] 实现管理员审批页面
- [x] 实现申请进度展示

### 第4周：内容管理 + 首页 ✅
**后端**
- [x] 实现资讯CRUD接口
- [x] 实现轮播图管理接口
- [x] 实现首页数据统计接口

**前端**
- [x] 实现首页（轮播图+数据看板+推荐宠物）
- [x] 实现资讯列表和详情页
- [x] 实现轮播图管理页面

### 第5周：论坛 + 消息客服 ✅
**后端**
- [x] 实现发帖/评论/点赞接口
- [x] 实现消息通知接口
- [x] 实现咨询/投诉接口

**前端**
- [x] 实现论坛列表和详情
- [x] 实现发帖功能
- [x] 实现消息中心
- [x] 实现在线咨询和投诉页面

### 第6周：管理后台 + 测试优化 ✅
**后端**
- [x] 完善管理后台功能
- [x] 实现数据统计接口
- [x] 实现操作日志
- [x] 实现数据库备份

**前端**
- [x] 完善管理后台页面
- [x] 实现数据看板图表
- [x] 全面测试
- [x] 性能优化

---

## 五、功能完成情况

### 前台用户端 ✅
- 登录/注册（支持管理员注册）
- 首页（轮播图、数据看板、推荐）
- 宠物领养（列表、筛选、详情、申请、收藏）
- 公益资讯（列表、详情）
- 交流论坛（发帖、评论、点赞）
- 个人中心（信息、偏好、领养、收藏、帖子、私信、通知、咨询、投诉）

### 后台管理端 ✅
- 数据看板（统计图表）
- 用户管理（列表、禁用、重置密码）
- 宠物管理（CRUD）
- 领养审批（通过/拒绝）
- 资讯管理（CRUD）
- 轮播图管理（CRUD）
- 论坛管理（下架、删除）
- 投诉管理（处理回复）
- 咨询管理（回复）
- 系统运维（操作日志、数据库备份）

---

## 六、API接口清单

### 认证接口
- POST /auth/register - 注册
- POST /auth/login - 登录
- POST /auth/logout - 登出
- GET /auth/info - 获取用户信息

### 宠物接口
- GET /pets - 宠物列表
- GET /pets/{id} - 宠物详情
- GET /pets/stats - 统计数据
- POST /pets/{id}/fav - 收藏
- POST /admin/pets - 新增宠物
- PUT /admin/pets/{id} - 编辑宠物
- DELETE /admin/pets/{id} - 删除宠物

### 领养接口
- POST /adoptions - 提交申请
- GET /adoptions - 我的申请
- GET /adoptions/{id} - 申请详情
- GET /adoptions/stats - 申请统计
- POST /admin/adoptions/{id}/approve - 审批通过
- POST /admin/adoptions/{id}/reject - 审批拒绝

### 资讯接口
- GET /articles - 资讯列表
- GET /articles/{id} - 资讯详情
- POST /admin/articles - 发布资讯
- PUT /admin/articles/{id} - 编辑资讯
- DELETE /admin/articles/{id} - 删除资讯

### 论坛接口
- GET /posts - 帖子列表
- GET /posts/{id} - 帖子详情
- POST /posts - 发帖
- POST /posts/{id}/comments - 评论
- POST /posts/{id}/like - 点赞
- DELETE /admin/posts/{id} - 删除帖子

### 其他接口
- GET /carousels - 轮播图列表
- GET /notifications - 通知列表
- POST /consultations - 提交咨询
- POST /complaints - 提交投诉
- GET /admin/system/backups - 备份列表
- POST /admin/system/backups - 创建备份

---

## 七、验收标准

### 功能验收 ✅
- [x] 用户可以注册/登录
- [x] 用户可以浏览、筛选、收藏宠物
- [x] 用户可以提交领养申请，查看进度
- [x] 管理员可以发布、编辑、删除宠物
- [x] 管理员可以审批领养申请
- [x] 管理员可以发布资讯、管理轮播图
- [x] 用户可以发帖、评论、点赞
- [x] 消息通知正常工作
- [x] 数据看板展示正确
- [x] 系统运维功能正常

### 性能目标 ✅
- 首页加载 < 3秒
- API响应 < 1秒
- 支持基础并发

---

## 八、项目总结

本项目通过以下策略实现快速开发：

1. **简化技术栈**：去除Spring Security、Swagger、Pinia等复杂框架
2. **精简数据表**：16张核心表，满足业务需求
3. **统一设计规范**：REST风格API、CSS变量主题
4. **复用组件**：Element Plus提供90%UI需求

项目已完成全部核心功能，系统运行稳定，满足毕业设计要求。