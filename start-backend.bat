@echo off
chcp 65001 >nul
title 教育平台 - 一键启动后端服务

echo ========================================
echo   教育平台后端服务一键启动脚本
echo ========================================
echo.

set PROJECT_DIR=D:\Projects\edu-platform-514

echo [1/7] 启动网关服务 (端口 8080)...
start "edu-gateway" cmd /k "cd /d %PROJECT_DIR% && mvn -pl edu-gateway spring-boot:run"
timeout /t 15 /nobreak >nul

echo [2/7] 启动用户服务 (端口 8081)...
start "edu-user" cmd /k "cd /d %PROJECT_DIR% && mvn -pl edu-user spring-boot:run"
timeout /t 10 /nobreak >nul

echo [3/7] 启动直播服务 (端口 8082)...
start "edu-live" cmd /k "cd /d %PROJECT_DIR% && mvn -pl edu-live spring-boot:run"
timeout /t 10 /nobreak >nul

echo [4/7] 启动互动服务 (端口 8083)...
start "edu-interactive" cmd /k "cd /d %PROJECT_DIR% && mvn -pl edu-interactive spring-boot:run"
timeout /t 10 /nobreak >nul

echo [5/7] 启动资源服务 (端口 8084)...
start "edu-resource" cmd /k "cd /d %PROJECT_DIR% && mvn -pl edu-resource spring-boot:run"
timeout /t 10 /nobreak >nul

echo [6/7] 启动数据分析服务 (端口 8085)...
start "edu-analytics" cmd /k "cd /d %PROJECT_DIR% && mvn -pl edu-analytics spring-boot:run"
timeout /t 10 /nobreak >nul

echo [7/7] 启动通知服务 (端口 8086)...
start "edu-notification" cmd /k "cd /d %PROJECT_DIR% && mvn -pl edu-notification spring-boot:run"
timeout /t 5 /nobreak >nul

echo.
echo ========================================
echo   所有后端服务已在独立窗口中启动！
echo   请等待各服务窗口显示 "Started" 字样
echo ========================================
echo.
echo 前端启动请另行执行：
echo   cd %PROJECT_DIR%\edu-frontend
echo   npm run dev
echo.
pause
