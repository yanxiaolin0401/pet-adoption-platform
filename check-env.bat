@echo off
setlocal enabledelayedexpansion
echo ============================================
echo   Pet Adoption Platform - Environment Check
echo ============================================
echo.

set ERROR_COUNT=0

:: Check Java JDK
echo [1/5] Checking Java JDK...
where java >nul 2>&1
if !errorlevel! equ 0 (
    echo       [OK] Java is installed
    java -version 2>&1 | findstr /i "version" > temp_java.txt
    set /p JAVA_VER=<temp_java.txt
    echo       Version: !JAVA_VER!
    del temp_java.txt
) else (
    echo       [FAIL] Java is not installed
    echo       Download: https://www.oracle.com/java/technologies/downloads/#java21
    set /a ERROR_COUNT+=1
)
echo.

:: Check Node.js
echo [2/5] Checking Node.js...
where node >nul 2>&1
if !errorlevel! equ 0 (
    echo       [OK] Node.js is installed
    node -v > temp_node.txt
    set /p NODE_VER=<temp_node.txt
    echo       Version: !NODE_VER!
    del temp_node.txt
) else (
    echo       [FAIL] Node.js is not installed
    echo       Download: https://nodejs.org/en/download/
    set /a ERROR_COUNT+=1
)
echo.

:: Check npm
echo [3/5] Checking npm...
where npm >nul 2>&1
if !errorlevel! equ 0 (
    echo       [OK] npm is installed
    npm -v > temp_npm.txt
    set /p NPM_VER=<temp_npm.txt
    echo       Version: !NPM_VER!
    del temp_npm.txt
) else (
    echo       [FAIL] npm is not installed
    set /a ERROR_COUNT+=1
)
echo.

:: Check Maven
echo [4/5] Checking Maven...
where mvn >nul 2>&1
if !errorlevel! equ 0 (
    echo       [OK] Maven is installed
    mvn -v 2>&1 | findstr "Apache Maven" > temp_mvn.txt
    set /p MVN_VER=<temp_mvn.txt
    echo       !MVN_VER!
    del temp_mvn.txt
) else (
    echo       [FAIL] Maven is not installed
    echo       Download: https://maven.apache.org/download.cgi
    set /a ERROR_COUNT+=1
)
echo.

:: Check MySQL
echo [5/5] Checking MySQL...
where mysql >nul 2>&1
if !errorlevel! equ 0 (
    echo       [OK] MySQL is installed
    mysql --version > temp_mysql.txt
    set /p MYSQL_VER=<temp_mysql.txt
    echo       !MYSQL_VER!
    del temp_mysql.txt
) else (
    echo       [FAIL] MySQL is not installed
    echo       Download: https://dev.mysql.com/downloads/mysql/
    set /a ERROR_COUNT+=1
)
echo.

:: Check project files
echo ============================================
echo   Project Files Check
echo ============================================
echo.

if exist "backend\pet-adoption-api\pom.xml" (
    echo       [OK] Backend project exists
) else (
    echo       [FAIL] Backend project missing
    set /a ERROR_COUNT+=1
)

if exist "frontend\pet-adoption-web\package.json" (
    echo       [OK] Frontend project exists
) else (
    echo       [FAIL] Frontend project missing
    set /a ERROR_COUNT+=1
)

if exist "backend\pet-adoption-api\src\main\resources\application.yml" (
    echo       [OK] Backend config exists
) else (
    echo       [FAIL] Backend config missing
    set /a ERROR_COUNT+=1
)

echo.
echo ============================================

if !ERROR_COUNT! equ 0 (
    echo   Result: All checks passed [OK]
    echo.
    echo   You can now start the project:
    echo   1. Backend: cd backend/pet-adoption-api && mvn spring-boot:run
    echo   2. Frontend: cd frontend/pet-adoption-web && npm install && npm run dev
) else (
    echo   Result: Found !ERROR_COUNT! issues [FAIL]
    echo.
    echo   Please install missing software as indicated above.
)

echo ============================================
echo.
pause