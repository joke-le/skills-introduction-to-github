@echo off
chcp 65001 >nul
title Android Studio 设置中文
echo.
echo ========================================
echo   Android Studio 改成中文（无需下载插件）
echo ========================================
echo.
echo 【重要】2024.2 及更新版本已内置中文，不用下插件！
echo.
echo 请在你已打开的 Android Studio 里操作：
echo.
echo   1. File -^> Settings  （或按 Ctrl+Alt+S）
echo   2. Appearance ^& Behavior -^> System Settings -^> Language and Region
echo   3. Override default language 选 Chinese (Simplified)
echo   4. Apply -^> OK -^> Restart
echo.
echo 详细图文说明见同目录：设置Studio中文.md
echo.
echo 按任意键打开详细说明文件...
pause >nul
start "" "%~dp0设置Studio中文.md"
