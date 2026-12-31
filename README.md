# LexiMind

[English](README.en.md)　·　`android`  ·  `kotlin`  ·  `room`  ·  `spaced-repetition`  ·  `vocabulary`

离线导入词表，在单词卡片上标记熟悉程度。应用按记忆等级安排下次复习，AI 解析可选。

<img src="media/demo.gif" alt="应用界面" width="280">

*应用界面* · [静态截图](media/run.png)

## 快速开始

在 Windows 安装 JDK 21、Android SDK 36 和模拟器。左滑进入导入页，选择科技词表。默认不需要密钥。请勿分发嵌有 LEXIMIND_AI_KEY 的 APK。

```shell
gradlew.bat assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
adb shell am start -W com.portfolio.leximind/.MainActivity
```

代码入口　[`app/src/main/java/com/portfolio/leximind/repository/WordRepository.kt`](app/src/main/java/com/portfolio/leximind/repository/WordRepository.kt)　·　[中文使用说明](GUIDE.zh-CN.md)

## 架构

```mermaid
flowchart LR
U[Fragments] <--> V[WordViewModel]
V <--> R[WordRepository]
R <--> D[Room]
R <--> A[Optional AI service]
```

## 业务流程

```mermaid
flowchart TD
A[Choose word list] --> B[Remove duplicates] --> C[Store words]
C --> D[Review due cards] --> E[Rate recall] --> F[Schedule next review] --> D
```

## 实验与边界

Pixel 7 模拟器上首次安装 Debug 包，读取 am start -W 的 TotalTime，导入科技词表并核对目录。单次冷启动，不代表真机平均速度。

**Cold start 2,280 ms · 55 words imported**
