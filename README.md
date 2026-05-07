# 流浪猫狗救援救助管理平台

## 项目简介

本项目是一个流浪猫狗救援救助管理平台，旨在解决当前流浪猫狗救助工作中信息管理混乱、流程不规范、数据统计困难、领养与志愿对接效率低等实际问题。系统采用前后端分离架构，利用信息化技术构建一套标准化、一体化、可视化的救助管理平台。

## 技术栈

### 前端

- **Vue 3.4.x** - 现代响应式框架
- **Vite 5.x** - 快速构建工具
- **Element Plus** - UI组件库
- **Vue Router 4.x** - 路由管理
- **Axios** - HTTP请求库
- **ECharts** - 数据可视化

### 后端

- **Spring Boot 3.2.x** - 核心框架
- **Spring Data JPA** - ORM框架
- **MySQL 8.0** - 数据库
- **JWT** - 身份认证（自定义实现）
- **Jakarta Validation** - 参数校验

## 项目结构

```
pet-adoption-platform/
├── backend/                          # 后端项目
│   └── pet-adoption-api/
│       ├── src/main/java/com/pet/adoption/
│       │   ├── PetAdoptionApplication.java    # 启动类
│       │   ├── aspect/                        # AOP切面
│       │   │   └── OperationLogAspect.java    # 操作日志切面
│       │   ├── config/                        # 配置类
│       │   │   ├── FileConfig.java            # 文件上传配置
│       │   │   ├── InterceptorConfig.java     # 拦截器配置
│       │   │   └── WebConfig.java             # Web配置（CORS）
│       │   ├── controller/                    # 控制器层（14个）
│       │   │   ├── AdoptionController.java    # 领养申请控制器
│       │   │   ├── ArticleController.java     # 资讯控制器
│       │   │   ├── CarouselController.java    # 轮播图控制器
│       │   │   ├── ComplaintController.java   # 投诉控制器
│       │   │   ├── ConsultationController.java# 咨询控制器
│       │   │   ├── FileUploadController.java  # 文件上传控制器
│       │   │   ├── HealthController.java      # 健康检查控制器
│       │   │   ├── MessageController.java     # 私信控制器
│       │   │   ├── NotificationController.java# 通知控制器
│       │   │   ├── PetController.java         # 宠物控制器
│       │   │   ├── PostController.java        # 帖子控制器
│       │   │   ├── SystemController.java      # 系统控制器
│       │   │   ├── UserController.java        # 用户控制器
│       │   │   └── VolunteerController.java   # 志愿者控制器
│       │   ├── dto/                           # 数据传输对象（20+个）
│       │   │   ├── request/                   # 请求DTO（5个）
│       │   │   └── response/                  # 响应DTO（5个）
│       │   ├── entity/                        # 实体类（16个）
│       │   ├── exception/                     # 异常处理（2个）
│       │   ├── interceptor/                   # 拦截器（1个）
│       │   ├── repository/                    # 数据访问层（14个）
│       │   ├── service/                       # 服务接口（13个）
│       │   │   └── impl/                      # 服务实现（13个）
│       │   └── util/                          # 工具类（3个）
│       ├── src/main/resources/
│       │   └── application.yml                # 应用配置
│       ├── pom.xml                            # Maven配置
│       ├── start-backend.bat                  # Windows启动脚本
│       └── start-backend.sh                   # Linux启动脚本
│
├── frontend/                         # 前端项目
│   └── pet-adoption-web/
│       ├── public/
│       │   └── agreement.html               # 领养协议页面
│       ├── src/
│       │   ├── api/                         # API接口（13个）
│       │   ├── components/                  # 组件
│       │   │   ├── admin/
│       │   │   │   └── AdminLayout.vue      # 管理后台布局
│       │   │   ├── business/
│       │   │   │   └── PetCard.vue          # 宠物卡片组件
│       │   │   └── common/
│       │   │       ├── Footer.vue           # 页脚组件
│       │   │       └── Navbar.vue           # 导航栏组件
│       │   ├── views/                       # 页面视图
│       │   │   ├── admin/                   # 管理后台页面（12个）
│       │   │   └── user/                    # 用户前台页面（18个）
│       │   ├── router/index.js              # 路由配置
│       │   ├── utils/                       # 工具函数（2个）
│       │   ├── App.vue                      # 根组件
│       │   ├── main.js                      # 入口文件
│       │   └── style.css                    # 全局样式
│       ├── index.html                       # HTML入口
│       ├── package.json                     # 依赖配置
│       ├── vite.config.js                   # Vite配置
│       ├── start-frontend.bat               # Windows启动脚本
│       └── start-frontend.sh                # Linux启动脚本
│
├── docs/                             # 文档目录
│   ├── api.md                        # API接口文档
|   ├── design_requirements.md             # 设计需求文档
|   ├── deployment.md                     # 依赖说明
|   ├── issues.md                         # 问题记录
|   ├── plan.md                           # 开发计划
|   └── development_log.md                # 开发日志
├── data/                             # 数据目录
|   ├── database.sql                  # 数据库脚本
|   ├── reset_pets.sql                  # 宠物数据重置脚本
|   ├── seed_data_1.sql                  # 种子数据脚本
├── pet_pictures/                     # 宠物图片资源（示例）
├── pet-images/                       # 宠物图片资源（示例）
├── check-env.bat                     # 环境检测脚本
├── check-env.sh                      # 环境检测脚本
└── README.md                         # 项目说明（本文件）
```

## 功能模块

### 前台用户端

| 模块     | 功能                                                                                 |
| -------- | ------------------------------------------------------------------------------------ |
| 首页     | 轮播图、数据看板、宠物推荐、资讯推荐、领养流程指引                                   |
| 宠物领养 | 宠物列表、多条件筛选、宠物详情、申请领养、收藏                                       |
| 公益资讯 | 资讯列表、资讯详情                                                                   |
| 交流论坛 | 帖子列表、发帖、帖子详情、点赞、评论                                                 |
| 个人中心 | 个人信息、领养偏好、我的领养、我的收藏、我的帖子、私信、消息通知、在线咨询、投诉反馈 |

### 后台管理端

| 模块       | 功能                                |
| ---------- | ----------------------------------- |
| 数据看板   | 宠物分布、领养趋势、核心数据统计    |
| 用户管理   | 用户列表、禁用/启用、重置密码、删除 |
| 宠物管理   | 宠物列表、新增、编辑、删除          |
| 领养审批   | 申请列表、审批通过/拒绝             |
| 资讯管理   | 资讯列表、新增、编辑、删除          |
| 轮播图管理 | 轮播图列表、上传、编辑、删除        |
| 论坛管理   | 帖子列表、下架、删除                |
| 投诉管理   | 投诉列表、处理回复                  |
| 咨询管理   | 咨询列表、回复                      |
| 系统运维   | 操作日志、数据库备份                |

## 快速启动

### 环境要求

- Java JDK 21+
- Node.js 18+
- MySQL 8.0+
- Maven 3.8+

### 环境检测

运行环境检测脚本，确认所有依赖已正确安装：

```bash
# Windows
check-env.bat

# Linux/Mac
./check-env.sh
```

详细环境配置请参考 [deployment](docs/deployment.md)

### 数据批量导入

```bash
cd <path_to_project>/pet-adoption-platform

# 导入数据库脚本
mysql -u root -p --default-character-set=utf8mb4 < data/database.sql

# 导入种子数据脚本
mysql -u root -p --default-character-set=utf8mb4 pet_adoption < data/seed_data_1.sql

# 导入宠物数据脚本
mysql -u root -p --default-character-set=utf8mb4 pet_adoption < data/reset_pets.sql
```

#### 数据库MySQL密码参数修改

**文件位置**：`backend/pet-adoption-api/src/main/resources/application.yml`

```yaml
spring:
  datasource:
    url: jdbc:mysql://<你的MySQL主机名>:3306/pet_adoption?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
  username: ${DB_USERNAME:<你的MySQL用户名>}
  password: ${DB_PASSWORD:<你的MySQL密码>}
```

### 后端启动

```bash
cd backend/pet-adoption-api
# 配置 application.yml 中的数据库连接信息
mvn spring-boot:run
# 或使用启动脚本
./start-backend.sh  # Linux/Mac
start-backend.bat   # Windows
```

**启动成功标志**：

- 控制台显示 "Started PetAdoptionApplication"
- 访问 http://localhost:8080/api/health 返回成功响应

### 前端启动

```bash
cd frontend/pet-adoption-web
npm install
npm run dev
# 或使用启动脚本
./start-frontend.sh  # Linux/Mac
start-frontend.bat   # Windows
```

**启动成功标志**：

- 控制台显示 "Local: http://localhost:5173/"
- 浏览器访问 http://localhost:5173 显示首页

### 访问地址

- 前端：http://localhost:5173
- 后端API：http://localhost:8080

## 默认账号

### 管理员注册

- 密钥：`admin2024`

### 默认管理员信息

| 项目               | 值                      |
| ------------------ | ----------------------- |
| 默认管理员认证密钥 | `admin2024`             |
| 默认管理员账号     | `manager1` / `manager2` |
| 默认管理员密码     | `123456`                |

### 忘记密码解决方法

通过数据库重置密码（密码：123456）：

```sql
UPDATE users
SET password_hash = '$2a$10$H.VxJCOtAq7cau.UOGDhruN7BcQlig/OhPMQACDKuBFdqtDrI3nrO'
WHERE username = 'manager1';
```

## 数据库配置

创建数据库：

```sql
CREATE DATABASE pet_adoption CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

配置 `application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/pet_adoption?useUnicode=true&characterEncoding=utf8
    username: root
    password: your_password
```

## 项目特色

1. **业务流程完整**：从浏览宠物到提交申请、审核审批、签署协议，形成完整的O2O业务闭环
2. **UI交互友好**：采用温暖治愈风格，卡片式设计，响应式布局
3. **安全规范**：JWT认证、身份证上传验证、操作日志记录
4. **功能丰富**：资讯、论坛、私信、咨询、投诉等社区功能
5. **数据可视化**：ECharts图表展示平台数据
6. **数据库备份**：支持JDBC方式完整备份，无需依赖外部工具

## 文件统计

| 类型           | 数量  |
| -------------- | ----- |
| Java文件       | 105个 |
| Vue文件        | 32个  |
| JavaScript文件 | 16个  |
| CSS文件        | 1个   |
| 配置文件       | 5个   |
| 文档文件       | 7个   |

## 许可证

本项目仅供学习交流使用。
