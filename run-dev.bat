@echo off
chcp 936 >nul
title 校园失物招领平台 - 开发模式
cd /d "%~dp0"

set "JAVA_HOME=D:\deepseek工作区\tools\jdk21\jdk-21.0.13.0.2+1"
set "MAVEN_BIN=D:\deepseek工作区\tools\maven\apache-maven-3.9.16\bin"
set "NODE_HOME=D:\deepseek工作区\tools\node\node-v24.21.0-win-x64"
set "MAVEN_REPO=D:\deepseek工作区\tools\m2repo"
set "PATH=%JAVA_HOME%\bin;%MAVEN_BIN%;%NODE_HOME%;%PATH%"

if not exist "tmp" mkdir "tmp"
set "TEMP=%cd%\tmp"
set "TMP=%cd%\tmp"

echo ============================================================
echo   开发模式：后端 mvn spring-boot:run + 前端 vite dev
echo   访问地址：http://localhost:5173
echo ============================================================
echo.

start "CampusBackend-DEV" /D "%~dp0backend" cmd /k "mvn -B -Dmaven.repo.local=%MAVEN_REPO% spring-boot:run"
timeout /t 5 /nobreak >nul
start "CampusFrontend-DEV" /D "%~dp0frontend" cmd /k "npm run dev -- --host 127.0.0.1 --port 5173"

echo [完成] 已打开后端与前端窗口，等待启动后访问 http://localhost:5173
pause
