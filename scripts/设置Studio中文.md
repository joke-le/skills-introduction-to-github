# Android Studio 改成中文（无需下载插件）

> 适用于 Android Studio **2024.2 及更新版本**（含 2026 Quail 3）。  
> 中文已**内置**，不需要从 Plugins 市场下载语言包。

---

## 方法一：内置语言设置（推荐，不用联网下载）

你的界面现在是英文，按下面**英文菜单**点：

### 步骤

1. 顶部点 **File** → **Settings**  
   （快捷键：**Ctrl + Alt + S**）

2. 左侧依次展开：  
   **Appearance & Behavior** → **System Settings** → **Language and Region**

3. 右侧找到 **Override default language**（覆盖默认语言）

4. 下拉选 **Chinese (Simplified)** 或 **中文（简体）**

5. 点 **Apply** → **OK**

6. 弹出重启提示 → 点 **Restart**（重启）

重启后整个 Android Studio 就是中文。

---

## 找不到 Language and Region？

说明版本较旧，试方法二；或先确认版本：

**Help → About** 看版本号  
- **2024.2.x / 2025.x / 2026.x** → 一定有 Language and Region，请仔细在 System Settings 里找  
- **2024.1 及更早** → 需要用插件（方法二）

---

## 方法二：离线安装中文插件（仅旧版 / 内置没有时）

Plugins 市场下不动时，用手动安装：

1. **File → Settings → Plugins**
2. 点右上角 **⚙**（齿轮）
3. **Install Plugin from Disk...**（从磁盘安装插件）
4. 选语言包 zip 文件（见下方获取方式）
5. **Restart IDE**

### 语言包 zip 获取

浏览器打开（需能访问 JetBrains）：

https://plugins.jetbrains.com/plugin/13710-chinese-simplified-language-pack----/versions/stable

- 看 Android Studio 版本（Help → About）
- 下载对应 **2024.2** 或 **2024.1** 的 **Download**
- 得到 `.zip` 不要解压，用「从磁盘安装」选它

---

## 方法三：不汉化，用英文菜单对照（零下载）

| 你要做的 | 英文菜单 |
|---------|---------|
| 打开项目 | **File → Open** |
| 设置 | **File → Settings** |
| 构建 APK | **Build → Build Bundle(s) / APK(s) → Build APK(s)** |
| 插件 | **Settings → Plugins** |
| 关于/看版本 | **Help → About** |
| 同步项目 | **File → Sync Project with Gradle Files** |

我们的 App 界面本身已是中文，Studio 用英文也能完成构建。

---

## 打开日程管家项目（汉化前后都一样）

1. **File → Open**
2. 选文件夹 **`android-app`**（不是整个仓库根目录）
3. **Trust Project**
4. 等右下角 Gradle 同步完成
5. **Build → Build Bundle(s) / APK(s) → Build APK(s)**

APK 在：`android-app\app\build\outputs\apk\debug\app-debug.apk`

---

## 常见问题

**Q：Override default language 里没有 Chinese？**  
升级 Android Studio 到 2024.2+，或用方法二插件。

**Q：Plugins 里搜 Chinese 安装失败？**  
不要用插件，直接用**方法一**内置语言。

**Q：改完还是英文？**  
必须 **Restart** 重启整个 IDE，不是只关项目窗口。
