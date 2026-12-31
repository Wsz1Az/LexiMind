# LexiMind

[简体中文](README.md)　·　`android`  ·  `kotlin`  ·  `room`  ·  `spaced-repetition`  ·  `vocabulary`

Import vocabulary offline, rate recall on flashcards and schedule reviews by memory level. AI explanations are optional.

<img src="media/demo.gif" alt="Application view" width="280">

*Application view* · [Still frame](media/run.png)

## Quick start

Use JDK 21, Android SDK 36 and an emulator on Windows. Swipe left and select the technology list. No key is needed. Never distribute APKs built with LEXIMIND_AI_KEY.

```shell
gradlew.bat assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
adb shell am start -W com.portfolio.leximind/.MainActivity
```

Source entry　[`app/src/main/java/com/portfolio/leximind/repository/WordRepository.kt`](app/src/main/java/com/portfolio/leximind/repository/WordRepository.kt)　·　[中文使用说明](GUIDE.zh-CN.md)

## Architecture

```mermaid
flowchart LR
U[Fragments] <--> V[WordViewModel]
V <--> R[WordRepository]
R <--> D[Room]
R <--> A[Optional AI service]
```

## Workflow

```mermaid
flowchart TD
A[Choose word list] --> B[Remove duplicates] --> C[Store words]
C --> D[Review due cards] --> E[Rate recall] --> F[Schedule next review] --> D
```

## Experiment and scope

Fresh debug install on a Pixel 7 emulator. Read TotalTime from am start -W, import the technology list and inspect the directory. One cold start, not a device average.

**Cold start 2,280 ms · 55 words imported**
