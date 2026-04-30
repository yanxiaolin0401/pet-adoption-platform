@echo off
setlocal
chcp 65001 >nul

REM Pet Adoption Platform - Frontend startup script (Windows)

pushd "%~dp0"
set "FRONTEND_PORT=5173"

echo ==========================================
echo   Pet Adoption Platform - Frontend
echo ==========================================
echo.

where node >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Node.js not found. Please install Node.js 18+.
    echo [HINT] See ..\..\docs\STARTUP.md
    goto :fail
)

where npm >nul 2>nul
if errorlevel 1 (
    echo [ERROR] npm not found. Please install Node.js properly.
    echo [HINT] See ..\..\docs\STARTUP.md
    goto :fail
)

REM Check if port 5173 is in use and kill the process
echo [INFO] Checking port %FRONTEND_PORT%...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":%FRONTEND_PORT% " ^| findstr "LISTENING"') do (
    echo [WARN] Port %FRONTEND_PORT% is in use by PID %%a, terminating...
    taskkill /F /PID %%a >nul 2>nul
    timeout /t 2 /nobreak >nul
)

echo [INFO] Node:
node -v
echo.

if not exist "node_modules" (
    echo [INFO] Installing dependencies...
    call npm install --registry=https://registry.npmmirror.com
    if errorlevel 1 (
        echo [WARN] npmmirror install failed, retrying with npm official registry...
        call npm install
        if errorlevel 1 goto :fail
    )
    echo.
)

where curl >nul 2>nul
if not errorlevel 1 (
    curl -s -m 2 -o nul http://localhost:8080/api/health
    if errorlevel 1 (
        echo [WARN] Backend health check failed: http://localhost:8080/api/health
        echo [WARN] Frontend may show "server error" until backend starts.
        echo.
    )
)

echo [INFO] Starting Vite dev server...
echo [INFO] Frontend URL: http://localhost:5173
echo [INFO] Press Ctrl+C to stop.
echo.

call npm run dev
if errorlevel 1 goto :fail
goto :end

:fail
echo.
echo [FAILED] Frontend start failed.
pause
exit /b 1

:end
popd
endlocal
