# Phase 1：郑大导入链路

- [x] 固定入口为郑大信息门户 `https://info.s.zzu.edu.cn/main.html`。
- [x] 接入 Android WebView 的 Chrome UA、登录态和 JS Bridge。
- [x] 新增 iframe 课表解析脚本，转换为应用导入 JSON。

## Notes

郑大首页的课表位于同源 `/student/for-std/course-table` frame；脚本从所有 frame 中定位含 `.course-name` 的课表表格。
