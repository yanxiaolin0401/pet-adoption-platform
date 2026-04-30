# 流浪猫狗救援救助管理平台 - API接口文档

## 基础信息

- **Base URL**: `http://localhost:8080/api`
- **统一返回结构**: 
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": 1777551943718
}
```

- **认证方式**: JWT Token
- **请求头**: `Authorization: Bearer <token>`

---

## 一、认证模块

### 1.1 用户注册
- **URL**: `POST /auth/register`
- **认证**: 否
- **请求体**:
```json
{
  "username": "testuser",
  "password": "123456",
  "nickname": "测试用户",
  "phone": "13800138000",
  "email": "test@example.com",
  "adminKey": "admin2024"  // 可选，管理员注册时需要
}
```
- **响应**:
```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "id": 1,
    "username": "testuser",
    "nickname": "测试用户",
    "role": "USER"
  }
}
```

### 1.2 用户登录
- **URL**: `POST /auth/login`
- **认证**: 否
- **请求体**:
```json
{
  "username": "testuser",
  "password": "123456"
}
```
- **响应**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "token": "eyJhbGciOiJIUzM4NCJ9...",
    "userId": 1,
    "username": "testuser",
    "nickname": "测试用户",
    "avatarUrl": null,
    "role": "USER",
    "expiresAt": 1777638343718
  }
}
```

### 1.3 获取当前用户信息
- **URL**: `GET /auth/info`
- **认证**: 是
- **响应**: 返回当前登录用户信息

### 1.4 退出登录
- **URL**: `POST /auth/logout`
- **认证**: 是
- **响应**: 返回成功消息

---

## 二、用户模块

### 2.1 获取个人资料
- **URL**: `GET /user/profile`
- **认证**: 是
- **响应**: 返回用户详细信息

### 2.2 修改个人资料
- **URL**: `PUT /user/profile`
- **认证**: 是
- **请求体**:
```json
{
  "nickname": "新昵称",
  "phone": "13900139000",
  "email": "new@example.com",
  "avatarUrl": "/api/images/avatar.jpg"
}
```

### 2.3 修改密码
- **URL**: `PUT /user/password`
- **认证**: 是
- **请求体**:
```json
{
  "oldPassword": "123456",
  "newPassword": "654321"
}
```

### 2.4 获取我的收藏
- **URL**: `GET /user/favorites`
- **认证**: 是
- **参数**: `page`, `size`
- **响应**: 返回收藏的宠物列表

### 2.5 获取我的帖子
- **URL**: `GET /user/posts`
- **认证**: 是
- **参数**: `page`, `size`
- **响应**: 返回用户发布的帖子列表

### 2.6 设置领养偏好
- **URL**: `POST /user/preference`
- **认证**: 是
- **请求体**:
```json
{
  "preferredSpecies": "CAT",
  "preferredBreed": "布偶猫",
  "preferredMinAge": 1,
  "preferredMaxAge": 36,
  "preferredGender": "MALE"
}
```

---

## 三、宠物模块

### 3.1 宠物列表
- **URL**: `GET /pets`
- **认证**: 否（登录后返回收藏状态）
- **参数**:
  - `page`: 页码（默认1）
  - `size`: 每页数量（默认10）
  - `species`: 物种（`CAT` | `DOG` | `OTHER`）
  - `healthStatus`: 健康状态（`HEALTHY` | `RECOVERING` | `CHRONIC`）
  - `adoptionStatus`: 领养状态（`AVAILABLE` | `ADOPTED` | `PENDING`）
  - `gender`: 性别（`MALE` | `FEMALE`）
  - `breed`: 品种（模糊匹配）
  - `minAge`: 最小月龄
  - `maxAge`: 最大月龄
  - `keyword`: 关键词搜索（名称/品种/性格）

- **响应**:
```json
{
  "code": 200,
  "data": {
    "content": [
      {
        "id": 1,
        "name": "雪球",
        "species": "CAT",
        "breed": "Ragdoll/布偶猫",
        "age": 12,
        "gender": "MALE",
        "healthStatus": "HEALTHY",
        "adoptionStatus": "AVAILABLE",
        "isSterilized": false,
        "coverImageUrl": "/api/images/pets/cat1.jpg",
        "viewCount": 157,
        "isFavorited": false
      }
    ],
    "totalPages": 10,
    "totalElements": 48,
    "numberOfElements": 10
  }
}
```

### 3.2 宠物详情
- **URL**: `GET /pets/{id}`
- **认证**: 否（登录后返回收藏状态）
- **响应**: 返回宠物完整信息，包含图片列表

### 3.3 增加浏览量
- **URL**: `POST /pets/{id}/view`
- **认证**: 否

### 3.4 收藏/取消收藏
- **URL**: `POST /pets/{id}/fav`
- **认证**: 是
- **响应**: 返回 `true`（已收藏）或 `false`（已取消）

### 3.5 查询收藏状态
- **URL**: `GET /pets/{id}/fav`
- **认证**: 是
- **响应**: 返回 `true` 或 `false`

### 3.6 宠物统计
- **URL**: `GET /pets/stats`
- **认证**: 否
- **响应**:
```json
{
  "code": 200,
  "data": {
    "totalPets": 48,
    "availablePets": 46,
    "adoptedPets": 2,
    "pendingPets": 1,
    "catCount": 24,
    "dogCount": 24,
    "otherCount": 0,
    "totalUsers": 4
  }
}
```

---

## 四、领养申请模块

### 4.1 提交领养申请
- **URL**: `POST /adoptions`
- **认证**: 是
- **请求体**:
```json
{
  "petId": 1,
  "applicationReason": "我非常喜欢这只猫咪，家里有足够的空间...",
  "housingType": "OWNED",
  "housingDescription": "三室一厅，有阳台",
  "idCardFrontUrl": "/api/images/idcard/front.jpg",
  "idCardBackUrl": "/api/images/idcard/back.jpg",
  "deliveryMethod": "SELF_PICKUP",
  "deliveryAddress": ""
}
```
- **字段说明**:
  - `housingType`: `OWNED`（自有住房）| `RENTED`（租房）| `OTHER`（其他）
  - `deliveryMethod`: `SELF_PICKUP`（自取）| `EXPRESS`（快递配送）
  - `deliveryAddress`: 快递配送时必填

### 4.2 我的申请列表
- **URL**: `GET /adoptions`
- **认证**: 是
- **参数**: `page`, `size`

### 4.3 申请详情
- **URL**: `GET /adoptions/{id}`
- **认证**: 是

### 4.4 检查是否已申请
- **URL**: `GET /adoptions/check?petId={petId}`
- **认证**: 是
- **响应**: 返回 `hasPendingOrApproved` 字段

### 4.5 申请统计
- **URL**: `GET /adoptions/stats`
- **认证**: 是
- **响应**:
```json
{
  "pending": 2,
  "approved": 1,
  "rejected": 0,
  "cancelled": 0
}
```

### 4.6 取消申请
- **URL**: `POST /adoptions/{id}/cancel`
- **认证**: 是
- **请求体**:
```json
{
  "cancelReason": "个人原因"
}
```

### 4.7 查看领养协议
- **URL**: `GET /adoptions/{id}/agreement`
- **认证**: 是

### 4.8 申请状态说明
| 状态 | 说明 |
|------|------|
| `PENDING` | 待审核 |
| `APPROVED` | 已通过 |
| `REJECTED` | 已拒绝 |
| `CANCELLED` | 已取消 |

---

## 五、资讯模块

### 5.1 资讯列表
- **URL**: `GET /articles`
- **认证**: 否
- **参数**: `page`, `size`, `keyword`

### 5.2 资讯详情
- **URL**: `GET /articles/{id}`
- **认证**: 否

### 5.3 热门资讯
- **URL**: `GET /articles/hot`
- **认证**: 否
- **参数**: `limit`（默认5）

---

## 六、论坛模块

### 6.1 帖子列表
- **URL**: `GET /posts`
- **认证**: 否
- **参数**: `page`, `size`, `category`
- **分类**: `GENERAL` | `ADOPTION_EXPERIENCE` | `PET_CARE` | `VOLUNTEER`

### 6.2 帖子详情
- **URL**: `GET /posts/{id}`
- **认证**: 否

### 6.3 发帖
- **URL**: `POST /posts`
- **认证**: 是
- **请求体**:
```json
{
  "title": "我的养猫心得",
  "content": "<p>养猫需要注意...</p>",
  "forumCategory": "PET_CARE"
}
```

### 6.4 获取帖子评论
- **URL**: `GET /posts/{id}/comments`
- **认证**: 否

### 6.5 发表评论
- **URL**: `POST /posts/{id}/comments`
- **认证**: 是
- **请求体**:
```json
{
  "content": "写得很好！"
}
```

### 6.6 点赞帖子
- **URL**: `POST /posts/{id}/like`
- **认证**: 是
- **响应**: 返回 `liked` 字段（true/false）

### 6.7 点赞评论
- **URL**: `POST /comments/{id}/like`
- **认证**: 是

---

## 七、轮播图模块

### 7.1 轮播图列表
- **URL**: `GET /carousels`
- **认证**: 否
- **响应**: 返回所有启用的轮播图

---

## 八、消息通知模块

### 8.1 通知列表
- **URL**: `GET /notifications`
- **认证**: 是
- **参数**: `page`, `size`

### 8.2 未读数量
- **URL**: `GET /notifications/unread-count`
- **认证**: 是

### 8.3 标记已读
- **URL**: `POST /notifications/{id}/read`
- **认证**: 是

### 8.4 全部标记已读
- **URL**: `POST /notifications/read-all`
- **认证**: 是

---

## 九、咨询模块

### 9.1 提交咨询
- **URL**: `POST /consultations`
- **认证**: 是
- **请求体**:
```json
{
  "consultType": "ADOPTION",
  "content": "请问领养流程是怎样的？"
}
```
- **咨询类型**: `ADOPTION` | `PET_CARE` | `TECHNICAL` | `OTHER`

### 9.2 我的咨询列表
- **URL**: `GET /consultations/my`
- **认证**: 是

---

## 十、投诉模块

### 10.1 提交投诉
- **URL**: `POST /complaints`
- **认证**: 是
- **请求体**:
```json
{
  "complaintType": "PLATFORM",
  "content": "投诉内容描述"
}
```
- **投诉类型**: `PLATFORM`（平台问题）| `OFFLINE`（线下问题）

### 10.2 我的投诉列表
- **URL**: `GET /complaints/my`
- **认证**: 是

---

## 十一、私信模块

### 11.1 私信列表
- **URL**: `GET /messages`
- **认证**: 是

### 11.2 获取与某用户的聊天记录
- **URL**: `GET /messages/{userId}`
- **认证**: 是

### 11.3 发送私信
- **URL**: `POST /messages`
- **认证**: 是
- **请求体**:
```json
{
  "receiverId": 2,
  "content": "你好，请问猫咪还在吗？"
}
```

---

## 十二、文件上传模块

### 12.1 图片上传
- **URL**: `POST /upload/image`
- **认证**: 是
- **请求**: `multipart/form-data`
- **字段**: `file`
- **响应**:
```json
{
  "code": 200,
  "data": {
    "url": "/api/images/2026/04/30/xxx.jpg"
  }
}
```

---

## 十三、管理后台接口

### 13.1 宠物管理

| Method | Path | 说明 |
|--------|------|------|
| POST | /admin/pets | 新增宠物（JSON） |
| POST | /admin/pets/upload | 新增宠物（文件上传） |
| PUT | /admin/pets/{id} | 编辑宠物 |
| DELETE | /admin/pets/{id} | 删除宠物 |

### 13.2 领养审批

| Method | Path | 说明 |
|--------|------|------|
| GET | /admin/adoptions | 申请列表 |
| GET | /admin/adoptions/{id} | 申请详情 |
| POST | /admin/adoptions/{id}/approve | 审批通过 |
| POST | /admin/adoptions/{id}/reject | 审批拒绝 |

**审批拒绝请求体**:
```json
{
  "reviewNotes": "拒绝原因说明"
}
```

### 13.3 资讯管理

| Method | Path | 说明 |
|--------|------|------|
| POST | /admin/articles | 新增资讯 |
| PUT | /admin/articles/{id} | 编辑资讯 |
| DELETE | /admin/articles/{id} | 删除资讯 |

### 13.4 轮播图管理

| Method | Path | 说明 |
|--------|------|------|
| POST | /admin/carousels | 新增轮播图 |
| PUT | /admin/carousels/{id} | 编辑轮播图 |
| DELETE | /admin/carousels/{id} | 删除轮播图 |

### 13.5 帖子管理

| Method | Path | 说明 |
|--------|------|------|
| GET | /admin/posts | 帖子列表 |
| PUT | /admin/posts/{id}/takedown | 下架帖子 |
| DELETE | /admin/posts/{id} | 删除帖子 |

### 13.6 用户管理

| Method | Path | 说明 |
|--------|------|------|
| GET | /admin/users | 用户列表 |
| PUT | /admin/users/{id}/status | 禁用/启用用户 |
| POST | /admin/users/{id}/reset-password | 重置密码 |
| DELETE | /admin/users/{id} | 删除用户 |

### 13.7 咨询管理

| Method | Path | 说明 |
|--------|------|------|
| GET | /admin/consultations | 咨询列表 |
| POST | /admin/consultations/{id}/reply | 回复咨询 |
| DELETE | /admin/consultations/{id} | 删除咨询 |

### 13.8 投诉管理

| Method | Path | 说明 |
|--------|------|------|
| GET | /admin/complaints | 投诉列表 |
| POST | /admin/complaints/{id}/reply | 回复投诉 |
| DELETE | /admin/complaints/{id} | 删除投诉 |

### 13.9 系统运维

| Method | Path | 说明 |
|--------|------|------|
| GET | /admin/system/logs | 操作日志列表 |
| GET | /admin/system/backups | 备份列表 |
| POST | /admin/system/backups | 创建备份 |
| GET | /admin/system/backups/{id}/download | 下载备份 |
| DELETE | /admin/system/backups/{id} | 删除备份 |

---

## 十四、健康检查

### 14.1 系统健康检查
- **URL**: `GET /health`
- **认证**: 否
- **响应**:
```json
{
  "code": 200,
  "data": {
    "name": "宠物救助领养平台",
    "description": "流浪猫狗救援救助管理平台",
    "version": "1.0.0",
    "status": "OK"
  }
}
```

---

## 十五、错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 400 | 请求参数错误 |
| 401 | 未登录或登录已过期 |
| 403 | 无权限访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## 十六、枚举值汇总

### 物种（Species）
- `CAT` - 猫
- `DOG` - 狗
- `OTHER` - 其他

### 健康状态（HealthStatus）
- `HEALTHY` - 健康
- `RECOVERING` - 康复中
- `CHRONIC` - 慢性病

### 领养状态（AdoptionStatus）
- `AVAILABLE` - 可领养
- `ADOPTED` - 已领养
- `PENDING` - 审核中

### 性别（Gender）
- `MALE` - 公
- `FEMALE` - 母

### 申请状态（ApplicationStatus）
- `PENDING` - 待审核
- `APPROVED` - 已通过
- `REJECTED` - 已拒绝
- `CANCELLED` - 已取消

### 住房类型（HousingType）
- `OWNED` - 自有住房
- `RENTED` - 租房
- `OTHER` - 其他

### 领取方式（DeliveryMethod）
- `SELF_PICKUP` - 自取
- `EXPRESS` - 快递配送

### 帖子分类（ForumCategory）
- `GENERAL` - 综合讨论
- `ADOPTION_EXPERIENCE` - 领养经验
- `PET_CARE` - 宠物护理
- `VOLUNTEER` - 志愿者活动

### 咨询类型（ConsultType）
- `ADOPTION` - 领养咨询
- `PET_CARE` - 宠物护理
- `TECHNICAL` - 技术问题
- `OTHER` - 其他

### 投诉类型（ComplaintType）
- `PLATFORM` - 平台问题
- `OFFLINE` - 线下问题

---

*文档更新时间：2026-04-30*