# 日程管家（Schedule Butler）

纯 **Android** 个人 AI 日程管家：对话录入 → 智能排程 → **你确认** → 到点提醒。

- 不要微信
- 不要自建服务器
- 联网调用 LLM（DeepSeek）理解人话
- 日程数据只存手机

---

## 浏览器预览

```bash
python3 -m http.server 8765
```

打开 [http://127.0.0.1:8765/preview/index.html](http://127.0.0.1:8765/preview/index.html)

> 预览为 UI/流程模拟；语音、LLM、到点提醒需安装 Android APK。

---

## Android App

完整说明见 [android-app/README.md](android-app/README.md)

```bash
cd android-app
./gradlew assembleDebug
```

APK：`android-app/app/build/outputs/apk/debug/app-debug.apk`

---

## 示例话术

```
明天下午3点开会，提前10分钟提醒我
今天要做：写报告2小时、买菜30分钟、跑步1小时
这周要把论文写完，一共6小时，优先上午
```

---

## 仓库结构

```
android-app/     # Kotlin 原生 Android 工程
preview/         # 浏览器 UI 预览
README.md
```
