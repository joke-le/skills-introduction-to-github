# 日程管家（Schedule Butler）

纯 Android 个人 AI 日程管家：**对话录入 → 智能排程 → 确认 → 到点提醒**。  
不需要微信，不需要自建服务器；联网仅用于调用 LLM API 理解你说的话。

> 浏览器预览见 [preview/index.html](../preview/index.html)（UI 流程模拟；完整能力需安装 APK）

---

## 功能

- **对话录入**：语音或文字，「明天下午 3 点开会」「今天要做写报告 2 小时、买菜 30 分钟」
- **智能排程**：根据已有日程和作息偏好，自动把任务排进空档
- **确认后生效**：所有安排先进入「待确认」，你点「确认执行」才写入并提醒
- **到点提醒**：AlarmManager 系统通知
- **本地存储**：Room 数据库，数据不上传
- **离线兜底**：未配置 API Key 时，使用简单规则解析常见中文句式

---

## 安装 APK（推荐）

### 方式一：自己构建

**环境要求：**

- Android Studio Ladybug+ 或 JDK 17 + Android SDK 35
- 网络（首次下载依赖）

```bash
cd android-app
./gradlew assembleDebug
```

APK 输出路径：

`android-app/app/build/outputs/apk/debug/app-debug.apk`

传到手机安装，允许「未知来源应用」。

### 方式二：Android Studio

1. 用 Android Studio 打开 `android-app/` 目录
2. 连接手机或启动模拟器
3. 点击 Run ▶

---

## 首次使用

1. 打开 App → **设置**
2. 填入 [DeepSeek API Key](https://platform.deepseek.com/)（推荐，理解人话更准确）
3. 调整作息：起床/睡觉/午休（影响自动排程）
4. 回到 **对话** 页，允许通知和麦克风权限
5. 说话或打字 → 到 **待确认** → 点「确认执行」

### 示例话术

```
明天下午3点开会，提前10分钟提醒我
今天要做：写报告2小时、买菜30分钟、跑步1小时
这周要把论文写完，一共6小时，优先上午
```

---

## 项目结构

```
android-app/
├── app/src/main/java/com/schedulebutler/
│   ├── ui/              # Compose 界面
│   ├── domain/          # LLM 解析、本地排程引擎
│   ├── data/            # Room 数据库
│   ├── network/         # DeepSeek API 客户端
│   └── service/         # 到点提醒
└── README.md
```

---

## 隐私说明

- 日程数据存在手机本地 SQLite
- 仅当你发送对话时，会将**当前这句话 + 简要日程摘要**发送到所配置的 LLM API
- 不运行任何自建后端

---

## 常见问题

**Q：没有 API Key 能用吗？**  
A：可以。简单句式（如「明天下午3点开会」）走离线规则；复杂排程建议配置 DeepSeek Key。

**Q：提醒不响？**  
A：设置 → 应用 → 日程管家 → 电池 → **不受限制**；并确保通知权限已开启。

**Q：换 API 提供商？**  
A：设置里改 API 地址和模型名，支持 OpenAI 兼容接口。
