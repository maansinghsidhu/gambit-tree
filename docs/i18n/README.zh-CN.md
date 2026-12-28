# 文档 — GambitTree (简体中文)

**GambitTree** (`com.northfield.gambittree`) 是一款精致的离线优先国际象棋开局库学习工作室，采用原生 Kotlin、Jetpack Compose、Material 3、Room 以及自定义 Compose `Canvas` 图形构建。

## 核心功能
- **分屏棋盘与可折叠变例树**：支持拖拽与点触的交互式矢量棋盘，搭配支持双指缩放的可折叠 PGN 走法树（`VariationTreeCanvas`）。
- **纯 Kotlin 国际象棋与 PGN 引擎**：完整的合法着法验证、FEN 解析、嵌套 RAV `( ... )` PGN 导入/导出、NAG 注释（`!`、`?`、`!!`、`!?`）、战术箭头绘制及确定性 64 位 Zobrist 转位检测。
- **SM-2 间隔重复变例训练器**：通过对手自动应着、提示、打卡记录及间隔调度，训练到期复习的白方或黑方开局线。
- **Android 分享目标与 Glance 小部件**：通过 Android 分享面板直接从其他应用接收 `.pgn` 文件或 PGN 文本，并提供用于 1 键日常训练的 Jetpack Glance 桌面小部件。
- **Pro 功能（Google Play Billing v8）**：
- 无限开局库与包含转位矩阵的完整变例准确率热力图
- **Gemini 2.5 Flash**（`com.google.firebase:firebase-ai`）中局兵的突破计划与边路陷阱批注生成器（附带确定性离线局面启发式算法回退）
- 品牌化 PDF 开局学习手册及多章节 PGN/CSV 批量 ZIP 导出
- 通过 Google Credential Manager + 租户隔离 Firebase Auth + 命名 Cloud Firestore 实现的可选多设备云端备份。

## 从源码构建
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```

## 隐私
核心开局库编辑、PGN 解析以及 SM-2 间隔重复训练在设备上 100% 离线运行，零广告且无需强制登录。请参阅 [PRIVACY_POLICY.zh-CN.md](PRIVACY_POLICY.zh-CN.md)。
