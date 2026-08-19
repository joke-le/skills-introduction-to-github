# 下载工具说明

## 提示「无法访问」怎么办？

Google 下载域名 `redirector.gvt1.com` 在国内经常被墙或被 hosts/广告拦截软件屏蔽。

### 优先试这 3 个办法

#### 办法 1：国内 Google 开发者站（最推荐）

浏览器打开：**https://developer.android.google.cn/studio**

1. 点 **「下载 Android Studio」**
2. 勾选同意条款
3. 再点下载

#### 办法 2：检查 hosts 文件

1. 以**管理员**打开记事本
2. 打开：`C:\Windows\System32\drivers\etc\hosts`
3. 删除含有以下内容的行：
   - `redirector.gvt1.com`
   - `dl.google.com`
4. 保存后重试下载

#### 办法 3：不装 Android Studio，直接下 APK

项目已配置 GitHub Actions 自动构建 APK：

1. 打开仓库 **Actions** 页
2. 选择 **Build Android APK** 工作流
3. 进入最新一次成功运行 → **Artifacts** → 下载 `schedule-butler-apk`
4. 解压得到 `app-debug.apk`，传到手机安装

---

## 一键下载脚本

双击 **`下载Android Studio.bat`**，会自动尝试多个下载源；全部失败时会自动打开国内下载页。

### 官方 / 备用直链

| 来源 | 链接 |
|------|------|
| 国内下载页 | https://developer.android.google.cn/studio |
| 工具站 | https://www.androiddevtools.cn |
| 旧版直链（有时更稳） | https://dl.google.com/dl/android/studio/install/2024.2.1.12/android-studio-2024.2.1.12-windows.exe |
