#!/bin/bash

echo "============================================"
echo "  流浪猫狗救援救助管理平台 - 环境检测工具"
echo "============================================"
echo ""

ERROR_COUNT=0

# 检测 Java JDK
echo "[1/5] 检测 Java JDK..."
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2)
    echo "      ✓ Java 已安装: $JAVA_VERSION"
else
    echo "      ✗ Java 未安装或未配置环境变量"
    echo "      下载地址: https://www.oracle.com/java/technologies/downloads/#java21"
    ((ERROR_COUNT++))
fi
echo ""

# 检测 Node.js
echo "[2/5] 检测 Node.js..."
if command -v node &> /dev/null; then
    NODE_VERSION=$(node -v)
    echo "      ✓ Node.js 已安装: $NODE_VERSION"
else
    echo "      ✗ Node.js 未安装或未配置环境变量"
    echo "      下载地址: https://nodejs.org/en/download/"
    ((ERROR_COUNT++))
fi
echo ""

# 检测 npm
echo "[3/5] 检测 npm..."
if command -v npm &> /dev/null; then
    NPM_VERSION=$(npm -v)
    echo "      ✓ npm 已安装: $NPM_VERSION"
else
    echo "      ✗ npm 未安装"
    ((ERROR_COUNT++))
fi
echo ""

# 检测 Maven
echo "[4/5] 检测 Maven..."
if command -v mvn &> /dev/null; then
    MVN_VERSION=$(mvn -v 2>&1 | grep "Apache Maven" | cut -d' ' -f3)
    echo "      ✓ Maven 已安装: $MVN_VERSION"
else
    echo "      ✗ Maven 未安装或未配置环境变量"
    echo "      下载地址: https://maven.apache.org/download.cgi"
    ((ERROR_COUNT++))
fi
echo ""

# 检测 MySQL
echo "[5/5] 检测 MySQL..."
if command -v mysql &> /dev/null; then
    MYSQL_VERSION=$(mysql --version | grep -oP 'Ver \K[0-9.]+')
    echo "      ✓ MySQL 已安装: $MYSQL_VERSION"
else
    echo "      ✗ MySQL 未安装或未配置环境变量"
    echo "      下载地址: https://dev.mysql.com/downloads/mysql/"
    ((ERROR_COUNT++))
fi
echo ""

# 检测项目文件
echo "============================================"
echo "  项目文件检测"
echo "============================================"
echo ""

if [ -f "backend/pet-adoption-api/pom.xml" ]; then
    echo "      ✓ 后端项目文件存在"
else
    echo "      ✗ 后端项目文件不存在"
    ((ERROR_COUNT++))
fi

if [ -f "frontend/pet-adoption-web/package.json" ]; then
    echo "      ✓ 前端项目文件存在"
else
    echo "      ✗ 前端项目文件不存在"
    ((ERROR_COUNT++))
fi

if [ -f "backend/pet-adoption-api/src/main/resources/application.yml" ]; then
    echo "      ✓ 后端配置文件存在"
else
    echo "      ✗ 后端配置文件不存在"
    ((ERROR_COUNT++))
fi

echo ""
echo "============================================"

if [ $ERROR_COUNT -eq 0 ]; then
    echo "  检测结果: 所有环境配置正常 ✓"
    echo ""
    echo "  您可以开始启动项目:"
    echo "  1. 后端: cd backend/pet-adoption-api && mvn spring-boot:run"
    echo "  2. 前端: cd frontend/pet-adoption-web && npm install && npm run dev"
else
    echo "  检测结果: 发现 $ERROR_COUNT 个问题 ✗"
    echo ""
    echo "  请根据上述提示安装缺失的软件"
fi

echo "============================================"
