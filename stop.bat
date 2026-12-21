@echo off
chcp 936 >nul
title 校园失物招领平台 - 停止服务
echo [停止] 正在释放 8080 与 5173 端口...
for %%p in (8080 5173) do (
  for /f "tokens=5" %%a in ('netstat -ano ^| findstr /c:":%%p " ^| findstr /c:"LISTENING"') do (
    echo       结束进程 PID=%%a（端口 %%p）
    taskkill /PID %%a /F >nul 2>&1
  )
)
echo [完成] 服务已停止。
pause
