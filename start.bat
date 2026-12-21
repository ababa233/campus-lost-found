@echo off
chcp 936 >nul
title 校园失物招领平台 - 启动
cd /d "%~dp0"

rem ===== 如更换环境，只需修改下面两行路径 =====
set "JAVA_HOME=D:\deepseek工作区\tools\jdk21\jdk-21.0.13.0.2+1"
set "MAVEN_BIN=D:\deepseek工作区\tools\maven\apache-maven-3.9.16\bin"
set "PATH=%JAVA_HOME%\bin;%MAVEN_BIN%;%PATH%"

echo ============================================================
echo    校园失物招领平台  Campus Lost and Found
echo    Spring Boot 4.1.1  /  Java 21  /  MySQL 8  /  Thymeleaf
echo ============================================================
echo.

if not exist "%JAVA_HOME%\bin\java.exe" (
    echo [错误] 未找到 JDK 21：%JAVA_HOME%
    echo        请用记事本修改本脚本顶部的 JAVA_HOME 路径。
    echo.
    pause
    exit /b 1
)

sc query MySQL80 | find "RUNNING" >nul
if errorlevel 1 (
    echo [提示] MySQL80 服务未运行，正在尝试启动 ...
    net start MySQL80 >nul 2>&1
    sc query MySQL80 | find "RUNNING" >nul
    if errorlevel 1 (
        echo [错误] MySQL 启动失败，请手动启动 MySQL80 服务后重试。
        echo.
        pause
        exit /b 1
    )
)

if not exist "target\campus-lost-found-0.0.1-SNAPSHOT.jar" (
    echo [构建] 未找到 jar 包，正在执行 mvn clean package -DskipTests ...
    call mvn -B clean package -DskipTests
    if errorlevel 1 (
        echo [错误] 构建失败，请查看上方的 Maven 输出。
        echo.
        pause
        exit /b 1
    )
)

echo [启动] 应用启动中，出现 "Started CampusLostFoundApplication" 即启动成功。
echo        然后浏览器访问：http://localhost:8080
echo [提示] 关闭本窗口或按 Ctrl+C 可停止服务。
echo.

if not exist "tmp" mkdir "tmp"
set "TEMP=%cd%\tmp"
set "TMP=%cd%\tmp"

java -Dfile.encoding=UTF-8 "-Djava.io.tmpdir=%cd%\tmp" -jar target\campus-lost-found-0.0.1-SNAPSHOT.jar

echo.
echo [退出] 应用已停止。
pause
