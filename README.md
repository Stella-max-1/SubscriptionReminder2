# 订阅提醒 · Android 原生版

这是与 iPhone SwiftUI 版功能一致的 Android Studio 工程，使用 Kotlin + Jetpack Compose 开发。

## 已实现

- 月度、季度、年度、自定义订阅周期
- 新增、编辑、删除订阅
- 记录充值平台、本周期费用、充值日期和到期日期
- 月均费用自动折算
- 周期中点、到期前 2 天、到期当天本地通知
- 手机重启或 App 更新后自动恢复提醒
- SharedPreferences 本地存储，无需服务器
- “静谧薄荷”Material 3 界面

## 打开与运行

1. 安装 Android Studio Ladybug 或更新版本。
2. 选择 **Open**，打开整个 `SubscriptionReminder-Android` 文件夹。
3. 等待 Gradle Sync 完成。
4. 选择 Android 模拟器或连接的安卓手机，点击 Run。
5. Android 13 及以上首次启动时允许通知权限。

最低支持 Android 8.0（API 26），目标版本为 Android 15（API 35）。

## 提醒说明

提醒默认在当地时间上午 10:00 发送。Android 12 及以上如果系统未允许“精确闹钟”，App 会自动使用系统允许的近似时间提醒；不同品牌手机的省电策略可能造成少量延迟，可在系统设置中允许该 App 后台运行与精确闹钟。
