@echo off
echo ====================================
echo   生命电量 - Windows MSI 打包器
echo ====================================
echo.
echo 正在打包 Windows 安装程序...
echo 这可能需要 5-10 分钟，请耐心等待...
echo.

cd /d %~dp0

REM 打包 MSI 安装程序
call gradlew.bat :composeApp:packageMsi

if errorlevel 1 (
    echo.
    echo 打包失败！请检查错误信息
    echo.
    pause
) else (
    echo.
    echo ====================================
    echo   打包成功！
    echo ====================================
    echo.
    echo 安装程序位置：
    echo composeApp\build\compose\binaries\main\msi\
    echo.
    echo 你可以分发该 MSI 文件给其他用户安装
    echo.
    pause
)

