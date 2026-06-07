@echo off
chcp 65001 >nul
title 在线教育平台 - 启动中...
echo.
echo  ========================================
echo   在线教育直播互动平台 - 一键启动
echo  ========================================
echo.
echo  正在以管理员权限启动 PowerShell 脚本...
echo.

PowerShell -NoProfile -ExecutionPolicy Bypass -File "%~dp0start.ps1"

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo  [错误] 启动失败，请检查以下内容：
    echo    1. 确保 Docker Desktop 已运行
    echo    2. 确保 Maven 已安装并配置到 PATH
    echo    3. 确保 Node.js 已安装（前端可选）
    echo.
    pause
)
