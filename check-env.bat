@echo off
setlocal

REM Explorer double-click: cmd /c closes the window when the batch ends.
REM If started with /c, open a new window that stays open (cmd /k).
if /i "%~1"=="_RUN_" goto :run
echo %CMDCMDLINE%| findstr /i /c:"/c" >nul 2>&1
if not errorlevel 1 (
    start "Pet Adoption - Env Check" cmd.exe /k call "%~f0" _RUN_
    exit /b 0
)

:run
cd /d "%~dp0"
title Pet Adoption - Environment Check

powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0check-env.ps1"
set ERR=%ERRORLEVEL%

echo.
pause
exit /b %ERR%
