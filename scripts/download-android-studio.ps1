# 一键下载 Android Studio（Windows 官方安装包）
# 用法：右键「使用 PowerShell 运行」，或在 PowerShell 中执行：
#   Set-ExecutionPolicy -Scope Process Bypass; .\download-android-studio.ps1

$ErrorActionPreference = "Stop"

$DownloadUrl = "https://redirector.gvt1.com/edgedl/android/studio/install/2026.1.3.8/android-studio-quail3-patch1-windows.exe"
$FileName = "android-studio-quail3-patch1-windows.exe"
$DestDir = Join-Path $env:USERPROFILE "Downloads"
$DestPath = Join-Path $DestDir $FileName

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Android Studio 官方安装包下载器" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "下载地址: Google 官方 (redirector.gvt1.com)"
Write-Host "保存位置: $DestPath"
Write-Host "文件大小: 约 1.5 GB，请耐心等待"
Write-Host ""

if (-not (Test-Path $DestDir)) {
    New-Item -ItemType Directory -Path $DestDir -Force | Out-Null
}

if (Test-Path $DestPath) {
    Write-Host "检测到已存在文件，跳过下载。" -ForegroundColor Yellow
    Write-Host "文件: $DestPath"
    $open = Read-Host "是否打开所在文件夹? (Y/n)"
    if ($open -ne "n" -and $open -ne "N") {
        explorer.exe $DestDir
    }
    exit 0
}

Write-Host "开始下载..." -ForegroundColor Green

try {
    # Windows 10+ 自带 curl
    curl.exe -L --progress-bar $DownloadUrl -o $DestPath
} catch {
    Write-Host "curl 下载失败，尝试 Invoke-WebRequest..." -ForegroundColor Yellow
    Invoke-WebRequest -Uri $DownloadUrl -OutFile $DestPath -UseBasicParsing
}

if (-not (Test-Path $DestPath)) {
    Write-Host "下载失败。请检查网络，或手动打开:" -ForegroundColor Red
    Write-Host "https://developer.android.com/studio"
    exit 1
}

$sizeMB = [math]::Round((Get-Item $DestPath).Length / 1MB, 1)
Write-Host ""
Write-Host "下载完成! (${sizeMB} MB)" -ForegroundColor Green
Write-Host "文件: $DestPath"
Write-Host ""
Write-Host "下一步: 双击该 .exe 文件安装 Android Studio" -ForegroundColor Cyan
Write-Host "安装时选 Standard，然后打开 android-app 文件夹构建 APK"
Write-Host ""

$run = Read-Host "是否现在打开安装程序? (Y/n)"
if ($run -ne "n" -and $run -ne "N") {
    Start-Process $DestPath
}
