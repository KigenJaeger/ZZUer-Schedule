# 豫见课表改造：项目概览

## 当前结构

- Android application，Kotlin + Jetpack Compose，Navigation 3 负责页面导航。
- Room/Proto 数据层保存课表、时间段、课表配置；`CourseConversionRepository` 已提供导入课程的落库入口。
- `CourseTableConversionScreen` 是“课表导入/导出”入口，当前通过学校目录选择适配器。
- `WebViewScreen` 使用 Android WebView 承载教务系统登录和适配器脚本，`AndroidBridge` 将 JS 课程 JSON 写入应用数据库。
- 学校和适配器数据来自 `assets/offline_repo` 与远程仓库，当前支持多校。

## 目标形态

应用品牌改为“豫见课表”，只保留郑州大学信息门户适配。启动后进入现有课表页；用户在“导入课表”中直接打开 `https://info.s.zzu.edu.cn/main.html`，使用 Chrome 内核 WebView 登录后进入“我的课表”。郑大首页会在 iframe 中加载 `/student/for-std/course-table`，导入脚本必须读取该 frame 的课程表 DOM，并转换为应用的 `ImportCourseJsonModel`。
