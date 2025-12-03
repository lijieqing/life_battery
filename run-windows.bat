@echo off
echo ====================================
echo   生命电量 - Windows 桌面版启动器
echo ====================================
echo.
echo 正在启动应用...
echo.

cd /d %~dp0

REM 运行 Compose Desktop 应用
call gradlew.bat :composeApp:run

if errorlevel 1 (
    echo.
    echo 启动失败！请检查：
    echo 1. 是否已安装 JDK 11+
    echo 2. 是否已完成 Gradle 同步
    echo 3. 查看上面的错误信息
    echo.
    pause
) else (
    echo.
    echo 应用已关闭
)

