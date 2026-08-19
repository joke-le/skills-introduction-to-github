@echo off
chcp 65001 >nul
title 下载 Android Studio
echo.
echo 正在启动官方安装包下载（约 1.5GB）...
echo 保存到: %USERPROFILE%\Downloads\android-studio-quail3-patch1-windows.exe
echo.

powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0download-android-studio.ps1"

echo.
pause
