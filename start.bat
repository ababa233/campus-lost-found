@echo off
chcp 936 >nul
title 校园失物招领平台 - 启动
cd /d "%~dp0"

rem ===== 以下三行按本机路径配置，换电脑时修改 =====
set "JAVA_HOME=D:\deepseek工作区\tools\jdk21\jdk-21.0.13.0.2+1"
set "MAVEN_BIN=D:\deepseek工作区\tools\maven\apache-maven-3.9.16\bin"
set "NODE_HOME=D:\deepseek工作区\tools\node\node-v24.21.0-win-x64"
set "MAVEN_REPO=D:\deepseek工作区\tools\m2repo"
set "PATH=%JAVA_HOME%\bin;%MAVEN_BIN%;%NODE_HOME%;%PATH%"

if not exist "tmp" mkdir "tmp"
set "TEMP=%cd%\tmp"
set "TMP=%cd%\tmp"

echo ============================================================
echo   校园失物招领平台  Campus Lost and Found
echo   后端 Spring Boot 4.1.1 / Java 21 / MySQL 8
echo   前端 Vue 3 + Vite + Element Plus
echo ============================================================
echo.

if not exist "%JAVA_HOME%\bin\java.exe" (
  echo [错误] 未找到 JDK 21：%JAVA_HOME%
  pause
  exit /b 1
)
if not exist "%NODE_HOME%\node.exe" (
  echo [错误] 未找到 Node.js：%NODE_HOME%
  echo       请修改本脚本顶部的 NODE_HOME 路径。
  pause
  exit /b 1
)

sc query MySQL80 | find "RUNNING" >nul
if errorlevel 1 (
  echo [提示] MySQL80 服务未运行，正在尝试启动...
  net start MySQL80 >nul 2>&1
  sc query MySQL80 | find "RUNNING" >nul
  if errorlevel 1 (
    echo [错误] MySQL 启动失败，请手动启动 MySQL80 服务。
    pause
    exit /b 1
  )
)

if not exist "backend\target\campus-lost-found-0.0.1-SNAPSHOT.jar" (
  echo [构建] 未找到后端 jar，正在构建...
  pushd backend
  call mvn -B "-Dmaven.repo.local=%MAVEN_REPO%" clean package -DskipTests
  if errorlevel 1 (
    popd
    echo [错误] 后端构建失败。
    pause
    exit /b 1
  )
  popd
)

if not exist "frontend\node_modules" (
  echo [安装] 正在安装前端依赖...
  pushd frontend
  call npm install --no-audit --no-fund
  if errorlevel 1 (
    popd
    echo [错误] 前端依赖安装失败。
    pause
    exit /b 1
  )
  popd
)

set "BACKEND_UP="
for /f "tokens=5" %%a in ('netstat -ano ^| findstr /c:":8080 " ^| findstr /c:"LISTENING"') do set "BACKEND_UP=1"
if not defined BACKEND_UP (
  echo [启动] 后端 http://localhost:8080
  start "CampusBackend" /D "%~dp0backend" cmd /k "java -Dfile.encoding=UTF-8 -Djava.io.tmpdir=%TEMP% -jar target\campus-lost-found-0.0.1-SNAPSHOT.jar"
) else (
  echo [提示] 8080 端口已有服务在运行，跳过后端启动。
)
timeout /t 8 /nobreak >nul

set "FRONTEND_UP="
for /f "tokens=5" %%a in ('netstat -ano ^| findstr /c:":5173 " ^| findstr /c:"LISTENING"') do set "FRONTEND_UP=1"
if not defined FRONTEND_UP (
  echo [启动] 前端 http://localhost:5173
  start "CampusFrontend" /D "%~dp0frontend" cmd /k "npm run dev -- --host 127.0.0.1 --port 5173"
) else (
  echo [提示] 5173 端口已有服务在运行，跳过前端启动。
)

echo.
echo [完成] 等待几秒后访问 http://localhost:5173
echo        默认管理员：admin / Admin@123456
echo        默认用户：student / Student@123456
echo [提示] 可运行 stop.bat 停止 8080 与 5173。
pause
