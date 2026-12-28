# 隐私政策 — GambitTree

**生效日期：** 2026年12月27日
**开发者：** Northfield Software LTD (Maani Singh)
**支持邮箱：** maanindersinghsidhu@gmail.com
**地址：** 89 Queens Head Road, Birmingham, UK
**公开政策网址：** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#gambit-tree

## 1. 离线优先架构与本地数据
GambitTree 使用 Android Room 和 DataStore 将您的国际象棋开局库、PGN 走法树、新着笔记以及 SM-2 间隔重复复习统计数据本地存储在您的设备上。您无需创建账号即可完全离线构建、导入、导出和训练开局库。

## 2. 可选云端同步与 Google 登录
如果您选择在**设置与同步**中登录 Google 账号以在多台设备间备份您的 Pro 开局库，GambitTree 将使用 Google Credential Manager 和 Firebase Authentication（在 `fleet-03-maani` / `gambit-tree-bpjcv` 下进行租户隔离）来验证您的账号，并将传输中加密的开局库记录存储在您的用户专属 Cloud Firestore 路径（`/users/{uid}/...`）中。您可以随时删除或停止同步。

## 3. Firebase AI Logic (Gemini 2.5 Flash)
当您点击**AI 开局计划**（Pro）时，GambitTree 仅通过 Firebase AI Logic 将所选的国际象棋 FEN 局面、PGN 分支着法及执方视角发送给 Gemini 2.5 Flash，以生成开局计划、兵的突破及陷阱警告。国际象棋提示词中不包含任何个人身份信息。

## 4. 应用内购 (Google Play Billing)
订阅和永久解锁由 Google Play Billing 安全处理。Northfield Software LTD 不会收集或存储支付卡详细信息。

## 5. 广告与第三方跟踪器
GambitTree 包含**零广告**、**零广告 SDK** 以及**零行为分析跟踪器**。

## 6. 权限
GambitTree 请求零敏感运行时权限（无位置、相机、麦克风、联系人或外部存储权限）。

## 7. 数据删除与联系方式
如需请求删除可选的云端备份数据或咨询隐私相关问题，请发送电子邮件至 **maanindersinghsidhu@gmail.com**。
