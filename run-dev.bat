@echo off
chcp 936 >nul
title 校园失物招领平台 - 开发模式
cd /d "%~dp0"

set "JAVA_HOME=D:\deepseek工作区\tools\jdk21\jdk-21.0.13.0.2+1"
set "MAVEN_BIN=D:\deepseek工作区\tools\maven\apache-maven-3.9.16\bin"
set "PATH=%JAVA_HOME%\bin;%MAVEN_BIN%;%PATH%"
set "MAVEN_OPTS=-Dfile.encoding=UTF-8"

echo ============================================================
echo    开发模式：mvn spring-boot:run
echo    访问地址：http://localhost:8080
echo ============================================================
echo.

if not exist "tmp" mkdir "tmp"
set "TEMP=%cd%\tmp"
set "TMP=%cd%\tmp"

call mvn -B spring-boot:run

echo.
echo [退出] 开发服务器已停止。
pause
