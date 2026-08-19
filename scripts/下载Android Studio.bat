@echo off
chcp 65001 >nul
title 下载 Android Studio
echo.
echo ========================================
echo   Android Studio 下载助手
echo   若失败会自动打开国内下载页
echo ========================================
echo.

powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0download-android-studio.ps1"

echo.
pause
