# 下载工具说明

## 一键下载 Android Studio（Windows）

我无法远程操作你的电脑，但项目里提供了**自动下载脚本**，双击即可从 Google 官方下载安装包。

### 用法

1. 从 GitHub 下载本项目 ZIP 并解压  
2. 进入 **`scripts`** 文件夹  
3. **双击** **`下载Android Studio.bat`**  
4. 等待下载完成（约 1.5 GB，保存到「下载」文件夹）  
5. 按提示双击 `.exe` 安装

### 或手动运行 PowerShell

```powershell
cd scripts
Set-ExecutionPolicy -Scope Process Bypass
.\download-android-studio.ps1
```

### 官方直链（可复制到浏览器/下载工具）

```
https://redirector.gvt1.com/edgedl/android/studio/install/2026.1.3.8/android-studio-quail3-patch1-windows.exe
```

### 下载失败？

- 检查网络；国内可试 VPN 或换时段
- 若提示 `redirector.gvt1.com` 无法访问，检查 `C:\Windows\System32\drivers\etc\hosts` 是否屏蔽了该域名
- 备用：打开 [https://developer.android.google.cn/studio](https://developer.android.google.cn/studio) 手动下载
