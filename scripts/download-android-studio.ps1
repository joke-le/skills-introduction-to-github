# 一键下载 Android Studio（Windows，含国内备用方案）
# 双击同目录下的「下载Android Studio.bat」运行

$ErrorActionPreference = "Continue"

$DestDir = Join-Path $env:USERPROFILE "Downloads"
$DestPath = Join-Path $DestDir "android-studio-installer.exe"

# 多个下载源，按顺序尝试
$Sources = @(
    @{
        Name = "Google 官方 (redirector.gvt1.com)"
        Url  = "https://redirector.gvt1.com/edgedl/android/studio/install/2026.1.3.8/android-studio-quail3-patch1-windows.exe"
    },
    @{
        Name = "Google 备用 (dl.google.com)"
        Url  = "https://dl.google.com/dl/android/studio/install/2026.1.3.8/android-studio-quail3-patch1-windows.exe"
    },
    @{
        Name = "稳定旧版 2024.2.1.12（国内较易访问）"
        Url  = "https://dl.google.com/dl/android/studio/install/2024.2.1.12/android-studio-2024.2.1.12-windows.exe"
        Dest = Join-Path $DestDir "android-studio-2024.2.1.12-windows.exe"
    }
)

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Android Studio 下载助手（Windows）" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查 hosts 是否屏蔽 Google 下载
$hostsPath = "$env:SystemRoot\System32\drivers\etc\hosts"
if (Test-Path $hostsPath) {
    $hostsContent = Get-Content $hostsPath -Raw -ErrorAction SilentlyContinue
    if ($hostsContent -match "redirector\.gvt1\.com|dl\.google\.com") {
        Write-Host "[警告] 你的 hosts 文件可能屏蔽了 Google 下载域名！" -ForegroundColor Red
        Write-Host "  文件: $hostsPath" -ForegroundColor Yellow
        Write-Host "  请用「记事本-管理员」打开，删除含 redirector.gvt1.com 的行后保存" -ForegroundColor Yellow
        Write-Host ""
    }
}

if (-not (Test-Path $DestDir)) {
    New-Item -ItemType Directory -Path $DestDir -Force | Out-Null
}

function Test-Url {
    param([string]$Url)
    try {
        $resp = Invoke-WebRequest -Uri $Url -Method Head -UseBasicParsing -TimeoutSec 15
        return $resp.StatusCode -ge 200 -and $resp.StatusCode -lt 400
    } catch {
        return $false
    }
}

function Download-File {
    param([string]$Url, [string]$Out)
    Write-Host "正在下载..." -ForegroundColor Green
    Write-Host "  $Url"
    curl.exe -L --retry 3 --connect-timeout 30 --progress-bar $Url -o $Out
    return (Test-Path $Out) -and ((Get-Item $Out).Length -gt 100MB)
}

$success = $false
foreach ($src in $Sources) {
    $out = if ($src.Dest) { $src.Dest } else { $DestPath }
    if ((Test-Path $out) -and ((Get-Item $out).Length -gt 100MB)) {
        Write-Host "已存在: $out" -ForegroundColor Yellow
        $DestPath = $out
        $success = $true
        break
    }
    Write-Host ""
    Write-Host "尝试: $($src.Name)" -ForegroundColor Cyan
    if (Download-File -Url $src.Url -Out $out) {
        Write-Host "下载成功!" -ForegroundColor Green
        $DestPath = $out
        $success = $true
        break
    }
    Write-Host "此源失败，尝试下一个..." -ForegroundColor Yellow
    if (Test-Path $out) { Remove-Item $out -Force -ErrorAction SilentlyContinue }
}

if (-not $success) {
    Write-Host ""
    Write-Host "自动下载全部失败。请用手动方式（见下方）" -ForegroundColor Red
    Write-Host ""
    Write-Host "【手动方式 1 - 国内官网页，推荐】" -ForegroundColor Cyan
    Write-Host "  1. 浏览器打开: https://developer.android.google.cn/studio"
    Write-Host "  2. 点「下载 Android Studio」"
    Write-Host "  3. 勾选同意条款后再点下载"
    Write-Host ""
    Write-Host "【手动方式 2 - 工具站】" -ForegroundColor Cyan
    Write-Host "  浏览器打开: https://www.androiddevtools.cn"
    Write-Host "  找到 Windows 版 android-studio-xxx-windows.exe 下载"
    Write-Host ""
    Write-Host "【手动方式 3 - 不装 Android Studio】" -ForegroundColor Cyan
    Write-Host "  直接从 GitHub Actions 下载已构建好的 APK（见项目 README）"
    Write-Host ""
    Start-Process "https://developer.android.google.cn/studio"
    Read-Host "按 Enter 退出"
    exit 1
}

$sizeMB = [math]::Round((Get-Item $DestPath).Length / 1MB, 1)
Write-Host ""
Write-Host "文件: $DestPath (${sizeMB} MB)" -ForegroundColor Green
Write-Host "下一步: 双击 .exe 安装，选 Standard"
Write-Host ""
$run = Read-Host "是否现在安装? (Y/n)"
if ($run -ne "n" -and $run -ne "N") {
    Start-Process $DestPath
}
