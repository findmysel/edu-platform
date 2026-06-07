@echo off
chcp 65001 >nul
title 在线教育平台 - 停止中...
echo.
echo  ========================================
echo   在线教育直播互动平台 - 一键停止
echo  ========================================
echo.

PowerShell -NoProfile -ExecutionPolicy Bypass -File "%~dp0stop.ps1"

echo.
pause
