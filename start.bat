@echo off
chcp 65001 >nul
echo ========================================
echo   绿色智能物流管理系统 - 一键启动
echo ========================================
echo.

echo [1/3] 检查环境...
java -version 2>nul
if errorlevel 1 (
    echo [错误] 未检测到Java，请安装JDK 17+
    pause
    exit /b 1
)
node -v 2>nul
if errorlevel 1 (
    echo [错误] 未检测到Node.js，请安装Node.js 18+
    pause
    exit /b 1
)
echo [OK] 环境检查通过
echo.

echo [2/3] 启动后端服务 (端口8088)...
cd /d "%~dp0backend"
start "后端服务" cmd /k "mvn spring-boot:run"
echo [OK] 后端启动中...
echo.

timeout /t 5 >nul

echo [3/3] 启动前端服务 (端口3000)...
cd /d "%~dp0frontend"
if not exist node_modules (
    echo 首次运行，安装前端依赖...
    call npm install
)
start "前端服务" cmd /k "npm run serve"
echo [OK] 前端启动中...
echo.

echo ========================================
echo   系统启动完成!
echo   前端地址: http://localhost:3000
echo   后端地址: http://localhost:8088
echo   默认账号: admin / admin123
echo ========================================
pause
