@echo off
chcp 65001 >nul
title 教育平台 - 一键启动前端

set PROJECT_DIR=D:\Projects\edu-platform-514

echo 正在启动前端服务...
cd /d %PROJECT_DIR%\edu-frontend
npm run dev
pause
