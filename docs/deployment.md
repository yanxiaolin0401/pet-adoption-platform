# 流浪猫狗救援救助管理平台 - 环境配置指南

## 一、硬件要求

| 项目     | 最低配置      | 推荐配置     |
| -------- | ------------- | ------------ |
| CPU      | 双核 2.0GHz   | 四核 2.5GHz+ |
| 内存     | 4GB           | 8GB+         |
| 硬盘     | 10GB可用空间  | 20GB+        |
| 操作系统 | Windows 10/11 | Windows 11   |

---

## 二、软件依赖

### 2.1 必需软件

#### Java JDK 21+

| 项目         | 说明                                                       |
| ------------ | ---------------------------------------------------------- |
| **版本要求** | JDK 21 或更高版本                                          |
| **下载地址** | https://www.oracle.com/java/technologies/downloads/#java21 |
| **安装路径** | 建议：`C:\Program Files\Java\jdk-21\`                      |
| **环境变量** | JAVA_HOME = JDK安装路径                                    |
| **验证命令** | `java -version`                                            |

**配置步骤**：

1. 下载并安装JDK
2. 设置环境变量：
   - `JAVA_HOME` = `C:\Program Files\Java\jdk-21`
   - `Path` 添加 `%JAVA_HOME%\bin`
3. 打开命令行验证：`java -version`

---

#### Node.js 18+

| 项目         | 说明                             |
| ------------ | -------------------------------- |
| **版本要求** | Node.js 18.x 或更高版本          |
| **下载地址** | https://nodejs.org/en/download/  |
| **安装路径** | 建议：`C:\Program Files\nodejs\` |
| **包含组件** | npm（自动安装）                  |
| **验证命令** | `node -v` 和 `npm -v`            |

**配置步骤**：

1. 下载LTS版本安装包
2. 安装时勾选"Add to PATH"
3. 打开命令行验证：`node -v`

---

#### MySQL 8.0+

| 项目         | 说明                                                |
| ------------ | --------------------------------------------------- |
| **版本要求** | MySQL 8.0 或更高版本                                |
| **下载地址** | https://dev.mysql.com/downloads/mysql/              |
| **安装路径** | 建议：`D:\Program Files\MySQL\MySQL Server 8.0\`    |
| **数据目录** | 建议：`D:\ProgramData\MySQL\MySQL Server 8.0\Data\` |
| **默认端口** | 3306                                                |
| **验证命令** | `mysql -u root -p`                                  |

**配置步骤**：

1. 下载MySQL Community Server
2. 安装时设置root密码（建议：简单易记）
3. 选择"Developer Default"配置类型
4. 设置字符集为utf8mb4
5. 完成后验证连接

---

#### Maven 3.8+

| 项目         | 说明                                                |
| ------------ | --------------------------------------------------- |
| **版本要求** | Maven 3.8.x 或更高版本                              |
| **下载地址** | https://maven.apache.org/download.cgi               |
| **安装路径** | 建议：`D:\Program Files\Apache\apache-maven-3.9.x\` |
| **环境变量** | MAVEN_HOME = Maven安装路径                          |
| **验证命令** | `mvn -v`                                            |

**配置步骤**：

1. 下载Binary zip archive
2. 解压到指定目录
3. 设置环境变量：
   - `MAVEN_HOME` = Maven安装路径
   - `Path` 添加 `%MAVEN_HOME%\bin`
4. 验证：`mvn -v`

---

#### Git（可选）

| 项目         | 说明                          |
| ------------ | ----------------------------- |
| **版本要求** | 最新版                        |
| **下载地址** | https://git-scm.com/downloads |
| **安装路径** | 建议：`C:\Program Files\Git\` |
| **验证命令** | `git --version`               |

---

### 2.2 开发工具（可选）

| 工具            | 用途              | 下载地址                                   |
| --------------- | ----------------- | ------------------------------------------ |
| VSCode          | 前端/后端代码编辑 | https://code.visualstudio.com/             |
| IntelliJ IDEA   | Java后端开发      | https://www.jetbrains.com/idea/download/   |
| MySQL Workbench | MySQL图形化管理   | https://dev.mysql.com/downloads/workbench/ |

---

## 三、项目配置

### 3.1 后端配置文件

**文件位置**：`backend/pet-adoption-api/src/main/resources/application.yml`

**必须修改的配置**：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/pet_adoption?useUnicode=true&characterEncoding=utf8
    username: root
    password: 你的MySQL密码 # ← 必须修改
    driver-class-name: com.mysql.cj.jdbc.Driver

jwt:
  secret: 你的JWT密钥 # ← 必须修改（至少32字符）
  expiration: 86400000

file:
  upload-path: ./uploads # ← 可修改为绝对路径
```

### 3.2 前端配置文件

**文件位置**：`frontend/pet-adoption-web/vite.config.js`

**默认配置**（无需修改）：

```javascript
server: {
  port: 5173,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

### 3.3 数据库初始化

**创建数据库**：

```sql
CREATE DATABASE pet_adoption CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

**执行方式**：

1. 使用MySQL Workbench或命令行连接MySQL
2. 执行上述SQL语句创建数据库
3. 启动后端项目，JPA会自动创建表结构

---

## 四.生产环境建议

1. 数据库
   - 独立账号，最小权限
   - 定期备份

2. 后端配置
   - 将 `spring.jpa.hibernate.ddl-auto` 改为 `validate`
   - 关闭 `show-sql`
   - 使用环境变量管理数据库密码/JWT密钥

3. 文件存储
   - 将 `file.upload-path` 指向持久化目录（非临时目录）
   - 增加对象存储/CDN（可选）

4. HTTPS
   - Nginx 配置 TLS 证书
   - 反向代理到后端服务

---

## 五、常见问题

### Q1: 后端启动报错 "Communications link failure"

**原因**：MySQL未启动或密码错误
**解决**：

1. 确认MySQL服务已启动
2. 检查application.yml中的数据库密码

### Q2: 前端启动报错 "ENOENT: no such file"

**原因**：依赖未安装
**解决**：执行 `npm install`

### Q3: 页面显示空白

**原因**：后端未启动或API代理失败
**解决**：

1. 确认后端已启动
2. 检查vite.config.js代理配置

### Q4: 登录后立即退出

**原因**：JWT密钥配置问题
**解决**：检查application.yml中的jwt.secret配置

---

## 六、环境检测脚本

项目提供一键环境检测脚本，运行方式：

```bash
# Windows
check-env.bat

# Linux/Mac
./check-env.sh
```

脚本会自动检测：

- Java JDK版本
- Node.js版本
- npm版本
- MySQL连接状态
- Maven版本

---

_文档更新时间：2026-04-30_
