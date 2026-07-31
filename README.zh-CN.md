# Codex 重置监控桌面小组件

[![构建 Android APK](https://github.com/sunjian37255-hub/codex-reset-widget/actions/workflows/build-apk.yml/badge.svg)](https://github.com/sunjian37255-hub/codex-reset-widget/actions/workflows/build-apk.yml)

[English](README.md)

一个轻量、多语言的 Android 桌面小组件，用于读取 Codex Runway 社区站点公开的额度重置信号。

> 非官方社区项目，与 OpenAI 及 Codex Runway 网站没有隶属或合作关系。

## 功能

- 读取 `https://codexreset.gitcdn.top/api/status.json`
- 使用 Android 原生 30 分钟小组件刷新周期
- 支持点击立即刷新
- 自动换算手机本地时区并显示倒计时
- 断网时保留上次成功结果
- 点击小组件主体打开数据源网站
- 无广告、无统计、无账号、无追踪 SDK、无第三方运行时依赖
- 仅申请联网权限，并关闭 Android 备份
- 支持 Android 6.0 及以上版本

## 支持语言

界面自动跟随 Android 系统语言：

- 英语
- 简体中文
- 日语
- 韩语
- 西班牙语
- 法语
- 德语
- 葡萄牙语（巴西）

其他语言默认显示英语。

## 安装

从 GitHub Release 或成功的 Actions 构建中下载 APK 并安装，然后：

1. 打开 **Codex 重置监控**，点击 **添加到桌面**；或
2. 长按桌面空白处，从小组件列表中添加。

Android 省电策略可能延迟自动刷新，手动刷新不受影响。

## 构建

需要：

- JDK 17
- Android SDK 35
- Gradle 8.9 或更高版本

```bash
gradle :app:assembleDebug
```

调试 APK：

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 正式签名

Release 构建从以下环境变量读取签名信息：

```text
ANDROID_KEYSTORE_PATH
ANDROID_KEYSTORE_PASSWORD
ANDROID_KEY_ALIAS
ANDROID_KEY_PASSWORD
```

GitHub Release 工作流需要配置以下仓库 Secrets：

```text
ANDROID_KEYSTORE_BASE64
ANDROID_KEYSTORE_PASSWORD
ANDROID_KEY_ALIAS
ANDROID_KEY_PASSWORD
```

不要把签名文件或密码提交到公开仓库。

## 数据与隐私

应用只申请联网权限。它会读取公开状态 JSON，并在 Android `SharedPreferences` 中缓存最近一次成功结果，不收集或上传用户数据。

详见 [PRIVACY.md](PRIVACY.md)。

## 数据来源与声明

小组件显示的是 `codexreset.gitcdn.top` 的社区维护信号。准确性、时间与可用性均取决于上游数据源；计划时间不代表 OpenAI 官方承诺。

详见 [NOTICE.md](NOTICE.md)。

## 许可证

MIT License，详见 [LICENSE](LICENSE)。
