@echo off
setlocal
chcp 65001 >nul

REM Pet Adoption Platform - Backend startup script (Windows)

pushd "%~dp0"
set "MAVEN_LOCAL_REPO=%CD%\.m2\repository"
set "BACKEND_PORT=8080"

echo ==========================================
echo   Pet Adoption Platform - Backend
echo ==========================================
echo.

where java >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Java not found. Please install JDK 21+ and add to PATH.
    goto :fail
)

where mvn >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Maven not found. Please install Maven 3.8+ and add to PATH.
    echo [HINT] See ..\..\docs\STARTUP.md
    goto :fail
)

REM Check if port 8080 is in use and kill the process
echo [INFO] Checking port %BACKEND_PORT%...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":%BACKEND_PORT% " ^| findstr "LISTENING"') do (
    echo [WARN] Port %BACKEND_PORT% is in use by PID %%a, terminating...
    taskkill /F /PID %%a >nul 2>nul
    timeout /t 2 /nobreak >nul
)

if not exist "%MAVEN_LOCAL_REPO%" (
    mkdir "%MAVEN_LOCAL_REPO%" >nul 2>nul
)

echo [INFO] Java:
java -version
echo.
echo [INFO] Maven:
call mvn -Dmaven.repo.local="%MAVEN_LOCAL_REPO%" -version
echo.

echo [INFO] Starting Spring Boot...
echo [INFO] Backend URL: http://localhost:8080/api
echo [INFO] Press Ctrl+C to stop.
echo.

call mvn -Dmaven.repo.local="%MAVEN_LOCAL_REPO%" spring-boot:run
if errorlevel 1 goto :fail

goto :end

:fail
echo.
echo [FAILED] Backend start failed.
pause
exit /b 1

:end
popd
endlocal
