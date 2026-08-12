# ZZUer 课表

面向郑州大学学生的 Android 课表工具。它将郑大教务课表导入、透明 Monet 主题、桌面组件和本地备份集中在一个轻量应用中。

> 首个公开版本：`v1.0.0` · Android 8.0（API 26）及以上

## 界面预览

| 周课表 | 今日课表 |
| --- | --- |
| ![周课表](picture/weekly-schedule.webp) | ![今日课表](picture/today-schedule.webp) |

| 桌面组件 | 个性化配置 |
| --- | --- |
| ![桌面组件](picture/widgets.png) | ![个性化配置](picture/personalization.webp) |

## 功能

- **郑大课表导入**：在「我的 → 课表导入/导出」中选择“在线导入郑州大学课表”，完成教务系统登录后导入。
- **周课表与今日课表**：快速查看当天安排、切换周次，并可直接编辑课程。
- **自定义外观**：支持自定义背景图、透明卡片、深浅模式，以及从背景图提取的 Monet 风格课程配色。
- **桌面组件**：提供今日、近两日和本周总览；周总览按统一时间轴排列，避免不同日期的早晚课程混在同一行。
- **本地备份**：支持 JSON 导入/导出与 ICS 日历导出，数据可离线保存。
- **课程提醒**：可按课程生成系统通知提醒。

## 安装

1. 在 [Releases](../../releases) 下载适合设备架构的 APK；大多数近年安卓手机选择 `arm64-v8a`。
2. 允许文件管理器安装未知来源应用后安装 APK。
3. 首次进入应用后设置开学日期；默认学期长度为 18 周。
4. 如需导入郑大课表，进入「我的 → 课表导入/导出 → 在线导入郑州大学课表」。

## 构建

项目使用 Gradle 和 JDK 21：

```bash
./gradlew :app:assembleProdRelease
```

发布签名通过根目录未提交的 `keystore.properties` 读取：

```properties
storeFile=signing/zzuer-schedule-release.jks
storePassword=your-store-password
keyAlias=zzuer-release
keyPassword=your-key-password
```

构建产物位于 `app/build/outputs/apk/prod/release/`。请妥善保管签名文件和密码；丢失后无法为同一包名更新应用。

## 应用标识

- 应用名称：ZZUer 课表
- Application ID：`com.kigenjaeger.zzuer.schedule`
- 首发版本：`1.0.0`（versionCode 1）

## 许可证与致谢

本项目遵循 [Apache License 2.0](LICENSE)。代码基于 [shiguangschedule](https://github.com/XingHeYuZhuan/shiguangschedule) 开源项目进行郑州大学场景适配，保留原项目许可证与版权声明。
