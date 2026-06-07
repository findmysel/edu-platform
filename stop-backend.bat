@echo off
chcp 65001 >nul
title 教育平台 - 停止所有后端服务

echo 正在关闭所有后端服务窗口...
taskkill /fi "WindowTitle eq edu-gateway" /f >nul 2>&1
taskkill /fi "WindowTitle eq edu-user" /f >nul 2>&1
taskkill /fi "WindowTitle eq edu-live" /f >nul 2>&1
taskkill /fi "WindowTitle eq edu-interactive" /f >nul 2>&1
taskkill /fi "WindowTitle eq edu-resource" /f >nul 2>&1
taskkill /fi "WindowTitle eq edu-analytics" /f >nul 2>&1
taskkill /fi "WindowTitle eq edu-notification" /f >nul 2>&1

echo 已停止所有后端服务！
pause
