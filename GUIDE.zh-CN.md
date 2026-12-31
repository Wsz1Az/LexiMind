# LexiMind

Android 单词学习应用，支持去重导入、本地存储、间隔复习和可选的 AI 单词分析。

使用 Android Studio 打开项目，同步 Gradle，安装 Android SDK 36 后运行 app。演示包名已匿名化。默认关闭 AI 请求。

本地调试可在构建前设置环境变量 `LEXIMIND_AI_KEY`。密钥会进入编译产物，切勿分发带密钥的 APK。正式发布时应通过后端代理调用。
