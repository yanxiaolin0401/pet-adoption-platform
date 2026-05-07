# API接口设计

## 一、RESTful API 概述

### 1.1 什么是RESTful API？

REST（Representational State Transfer）是一种软件架构风格，基于HTTP协议进行通信。

**核心原则**：
- 每个资源有唯一的URI（统一资源标识符）
- 使用HTTP方法表示操作类型
- 无状态，每次请求包含所有信息
- 返回JSON格式数据

### 1.2 HTTP方法对应操作

| HTTP方法 | 操作 | 示例 |
|----------|------|------|
| GET | 查询 | GET /pets 获取宠物列表 |
| POST | 创建 | POST /pets 新增宠物 |
| PUT | 更新 | PUT /pets/1 更新ID为1的宠物 |
| DELETE | 删除 | DELETE /pets/1 删除ID为1的宠物 |

### 1.3 URL设计规范

```
# 好的设计
GET    /pets           # 获取宠物列表
GET    /pets/1         # 获取ID为1的宠物
POST   /pets           # 新增宠物
PUT    /pets/1         # 更新ID为1的宠物
DELETE /pets/1         # 删除ID为1的宠物
GET    /pets/1/images  # 获取ID为1宠物的图片列表

# 不好的设计
GET    /getPets        # 动词不应出现在URL中
POST   /createPet      # 同上
GET    /pet?id=1       # 应使用路径参数
```

---

## 二、统一响应格式

### 2.1 Result类设计

所有API返回统一格式：

```java
// Result.java
public class Result<T> {
    private int code;           // 状态码
    private String message;     // 提示信息
    private T data;             // 数据（泛型）
    private long timestamp;     // 时间戳

    // 成功响应
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("操作成功");
        result.setData(data);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    // 成功响应（无数据）
    public static <T> Result<T> success() {
        return success(null);
    }

    // 失败响应
    public static <T> Result<T> error(int code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    // 常用错误响应
    public static <T> Result<T> badRequest(String message) {
        return error(400, message);
    }

    public static <T> Result<T> unauthorized(String message) {
        return error(401, message);
    }

    public static <T> Result<T> forbidden(String message) {
        return error(403, message);
    }

    public static <T> Result<T> notFound(String message) {
        return error(404, message);
    }

    public static <T> Result<T> serverError(String message) {
        return error(500, message);
    }
}
```

### 2.2 响应示例

**成功响应**：
```json
{
    "code": 200,
    "message": "操作成功",
    "data": {
        "id": 1,
        "name": "小白",
        "species": "CAT",
        "breed": "英短"
    },
    "timestamp": 1715000000000
}
```

**失败响应**：
```json
{
    "code": 400,
    "message": "宠物名称不能为空",
    "data": null,
    "timestamp": 1715000000000
}
```

### 2.3 分页响应

```java
// PageResult.java
public class PageResult<T> {
    private List<T> content;      // 数据列表
    private long totalElements;   // 总记录数
    private int totalPages;       // 总页数
    private int currentPage;      // 当前页码
    private int pageSize;         // 每页大小

    public static <T> PageResult<T> of(Page<T> page) {
        PageResult<T> result = new PageResult<>();
        result.setContent(page.getContent());
        result.setTotalElements(page.getTotalElements());
        result.setTotalPages(page.getTotalPages());
        result.setCurrentPage(page.getNumber() + 1);  // 前端页码从1开始
        result.setPageSize(page.getSize());
        return result;
    }
}
```

**分页响应示例**：
```json
{
    "code": 200,
    "message": "操作成功",
    "data": {
        "content": [
            {"id": 1, "name": "小白"},
            {"id": 2, "name": "小黑"}
        ],
        "totalElements": 50,
        "totalPages": 5,
        "currentPage": 1,
        "pageSize": 10
    },
    "timestamp": 1715000000000
}
```

---

## 三、API接口分类

### 3.1 公开接口（无需登录）

```
认证相关
├── POST /auth/register     # 用户注册
├── POST /auth/login        # 用户登录
└── POST /auth/logout       # 用户登出

宠物相关
├── GET /pets               # 宠物列表
├── GET /pets/{id}          # 宠物详情
└── GET /pets/{id}/images   # 宠物图片

资讯相关
├── GET /articles           # 资讯列表
└── GET /articles/{id}      # 资讯详情

论坛相关
├── GET /posts              # 帖子列表
└── GET /posts/{id}         # 帖子详情
```

### 3.2 用户接口（需登录）

```
用户中心
├── GET /auth/info              # 获取当前用户信息
├── PUT /users/profile          # 更新个人信息
└── PUT /users/password         # 修改密码

领养申请
├── POST /adoptions             # 提交申请
├── GET /adoptions              # 我的申请列表
├── GET /adoptions/{id}         # 申请详情
└── DELETE /adoptions/{id}      # 取消申请

收藏功能
├── POST /pets/{id}/fav         # 收藏/取消收藏
└── GET /users/favorites        # 我的收藏

论坛功能
├── POST /posts                 # 发布帖子
├── PUT /posts/{id}             # 编辑帖子
├── DELETE /posts/{id}          # 删除帖子
├── POST /posts/{id}/like       # 点赞
└── POST /posts/{id}/comments   # 评论
```

### 3.3 管理员接口（需管理员权限）

```
宠物管理
├── POST /admin/pets            # 新增宠物
├── PUT /admin/pets/{id}        # 编辑宠物
└── DELETE /admin/pets/{id}     # 删除宠物

领养审批
├── GET /admin/adoptions        # 申请列表
├── POST /admin/adoptions/{id}/approve  # 通过
└── POST /admin/adoptions/{id}/reject   # 拒绝

资讯管理
├── POST /admin/articles        # 发布资讯
├── PUT /admin/articles/{id}    # 编辑资讯
└── DELETE /admin/articles/{id} # 删除资讯

用户管理
├── GET /admin/users            # 用户列表
├── PUT /admin/users/{id}/status # 禁用/启用用户
└── DELETE /admin/users/{id}    # 删除用户

系统管理
├── GET /admin/stats/dashboard  # 数据看板
├── GET /admin/backups          # 备份列表
└── POST /admin/backups         # 创建备份
```

---

## 四、接口详细设计

### 4.1 用户注册

**请求**：
```
POST /api/auth/register
Content-Type: application/json

{
    "username": "testuser",
    "password": "123456",
    "nickname": "测试用户",
    "phone": "13800138000",
    "role": "USER"           // USER或ADMIN（管理员需要密钥）
}
```

**响应**：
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

**错误情况**：
```json
{
    "code": 400,
    "message": "用户名已存在"
}
```

### 4.2 用户登录

**请求**：
```
POST /api/auth/login
Content-Type: application/json

{
    "username": "testuser",
    "password": "123456"
}
```

**响应**：
```json
{
    "code": 200,
    "message": "登录成功",
    "data": {
        "token": "eyJhbGciOiJIUzI1NiIs...",
        "user": {
            "id": 1,
            "username": "testuser",
            "nickname": "测试用户",
            "role": "USER"
        }
    }
}
```

### 4.3 宠物列表

**请求**：
```
GET /api/pets?species=CAT&status=AVAILABLE&keyword=小白&page=1&size=12
```

**参数说明**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| species | String | 否 | 物种：CAT/DOG/OTHER |
| status | String | 否 | 状态：AVAILABLE/ADOPTED/PENDING |
| keyword | String | 否 | 搜索关键词 |
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页数量，默认12 |

**响应**：
```json
{
    "code": 200,
    "message": "操作成功",
    "data": {
        "content": [
            {
                "id": 1,
                "name": "小白",
                "species": "CAT",
                "breed": "英短蓝猫",
                "age": 12,
                "gender": "MALE",
                "healthStatus": "HEALTHY",
                "adoptionStatus": "AVAILABLE",
                "coverImageUrl": "/images/cat1.jpg",
                "viewCount": 100
            }
        ],
        "totalElements": 50,
        "totalPages": 5,
        "currentPage": 1,
        "pageSize": 12
    }
}
```

### 4.4 提交领养申请

**请求**：
```
POST /api/adoptions
Authorization: Bearer eyJhbGciOiJIUzI1NiIs...
Content-Type: application/json

{
    "petId": 1,
    "applicationReason": "我很喜欢猫，家里有足够的空间...",
    "housingType": "OWNED",
    "housingDescription": "两室一厅，80平米",
    "idCardFrontUrl": "/images/id_front.jpg",
    "idCardBackUrl": "/images/id_back.jpg",
    "deliveryMethod": "SELF_PICKUP",
    "deliveryAddress": "北京市朝阳区xxx"
}
```

**响应**：
```json
{
    "code": 200,
    "message": "申请提交成功",
    "data": {
        "id": 1,
        "applicationNo": "AD20240501001",
        "status": "PENDING",
        "createdAt": "2024-05-01T10:00:00"
    }
}
```

### 4.5 审批申请

**通过申请**：
```
POST /api/admin/adoptions/1/approve
Authorization: Bearer eyJhbGciOiJIUzI1NiIs...
Content-Type: application/json

{
    "reviewNotes": "审核通过，申请人条件符合要求"
}
```

**拒绝申请**：
```
POST /api/admin/adoptions/1/reject
Authorization: Bearer eyJhbGciOiJIUzI1NiIs...
Content-Type: application/json

{
    "reviewNotes": "申请人居住环境不适合养宠物"
}
```

---

## 五、错误处理

### 5.1 HTTP状态码

| 状态码 | 说明 | 使用场景 |
|--------|------|----------|
| 200 | 成功 | 请求处理成功 |
| 400 | 请求错误 | 参数校验失败 |
| 401 | 未授权 | 未登录或Token失效 |
| 403 | 禁止访问 | 无权限 |
| 404 | 未找到 | 资源不存在 |
| 500 | 服务器错误 | 程序异常 |

### 5.2 业务错误码

| 错误码 | 说明 |
|--------|------|
| 1001 | 用户名已存在 |
| 1002 | 用户名或密码错误 |
| 1003 | 账号已被禁用 |
| 2001 | 宠物不存在 |
| 2002 | 宠物已被领养 |
| 3001 | 申请不存在 |
| 3002 | 申请已处理 |
| 4001 | 帖子不存在 |

### 5.3 全局异常处理

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 业务异常
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        return Result.error(e.getCode(), e.getMessage());
    }

    // 参数校验异常
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
            .map(FieldError::getDefaultMessage)
            .collect(Collectors.joining(", "));
        return Result.badRequest(message);
    }

    // 其他异常
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.serverError("系统繁忙，请稍后重试");
    }
}
```

---

## 六、接口安全

### 6.1 Token认证

```
请求流程：
1. 前端登录获取Token
2. 存储Token到localStorage
3. 每次请求在Header中携带Token

请求头格式：
Authorization: Bearer eyJhbGciOiJIUzI1NiIs...
```

### 6.2 权限控制

```java
// 拦截器配置
@Configuration
public class InterceptorConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
            .addPathPatterns("/**")                    // 拦截所有请求
            .excludePathPatterns(                      // 排除公开接口
                "/auth/login",
                "/auth/register",
                "/pets",
                "/pets/*",
                "/articles",
                "/articles/*",
                "/posts",
                "/posts/*",
                "/images/**"
            );
    }
}
```

### 6.3 管理员权限校验

```java
// 在Controller中校验
@GetMapping("/admin/users")
public Result<Page<UserDTO>> getUserList(HttpServletRequest request) {
    String role = (String) request.getAttribute("userRole");
    if (!"ADMIN".equals(role)) {
        throw new BusinessException(403, "无权限访问");
    }
    // ...
}
```

---

## 七、API测试

### 7.1 使用Postman测试

1. 创建新请求
2. 设置请求方法和URL
3. 添加请求头（Content-Type, Authorization）
4. 添加请求体（JSON格式）
5. 发送请求，查看响应

### 7.2 使用curl命令测试

```bash
# 登录
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'

# 获取宠物列表
curl http://localhost:8080/api/pets

# 收藏宠物（需要Token）
curl -X POST http://localhost:8080/api/pets/1/fav \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIs..."
```

---

## 八、下一步学习

- [06-核心功能实现](06-核心功能实现.md) - 了解功能代码实现
- [08-前端页面开发](08-前端页面开发.md) - 学习前端如何调用API
