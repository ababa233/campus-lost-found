@echo off
title 校园失物招领平台 - 停止服务
echo [停止] 正在释放 8080 端口 ...
set "FOUND="
for /f "tokens=5" %%a in ('netstat -ano ^| findstr /c:":8080" ^| findstr /c:"LISTENING"') do (
    echo        结束进程 PID=%%a
    taskkill /PID %%a /F >nul 2>&1
    set "FOUND=1"
)
if not defined FOUND echo        8080 端口当前没有监听进程。
echo [完成] 服务已停止。
pause
