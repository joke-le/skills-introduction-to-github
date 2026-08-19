# 校助账本 · 语音记账

自己用的语音/文字记账页：说完自动整理成表格，区分 **代收货款** 与 **服务费收入**。

## 浏览器预览

在项目根目录启动静态服务后打开：

```bash
cd /workspace
python3 -m http.server 8765
```

预览地址：[http://127.0.0.1:8765/preview/index.html](http://127.0.0.1:8765/preview/index.html)

也可直接用 Chrome / Edge 打开 [`preview/index.html`](preview/index.html)（语音识别建议用 localhost 或 https）。

> 浏览器预览为 UI/流程模拟，数据保存在本机 localStorage，不会上传服务器。

## 怎么说

自然说话即可，例如：

```
0820第一单 iPad，买家小王，意向金30块进账，服务费10块
转卖家780块，付代理张三3块
```

## 功能

- 语音转文字（Web Speech API）
- 自动识别：代收、服务费、转卖家、退款、代理佣金
- 流水表格 + 压着货款 / 服务费汇总
- 导出 CSV（给代账或自己存档）
- 数据仅存本机
