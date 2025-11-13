@echo off
chcp 65001 >nul
echo ========================================
echo   学习进度记账管理系统 - 启动脚本
echo ========================================
echo.

echo [1/3] 检查Java环境...
java -version >nul 2>&1
if errorlevel 1 (
    echo 错误：未找到Java，请先安装JDK 17或更高版本
    echo 下载地址：https://www.oracle.com/java/technologies/downloads/
    pause
    exit /b 1
)

echo [2/3] 检查Maven环境...
mvn -version >nul 2>&1
if errorlevel 1 (
    echo 错误：未找到Maven，请先安装Maven
    echo 下载地址：https://maven.apache.org/download.cgi
    pause
    exit /b 1
)

echo [3/3] 正在启动服务器...
echo.
echo 服务器启动后，请在浏览器中访问: http://localhost:8080
echo 按 Ctrl+C 可以停止服务器
echo.
echo ========================================
echo.

mvn spring-boot:run

pause
