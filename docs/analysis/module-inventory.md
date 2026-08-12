# 模块清单

| 模块 | 当前职责 | 改造动作 | 风险 |
|---|---|---|---|
| `ui.schedule` / `data.db.main` | 展示与保存课表 | 保留，作为郑大导入后的目标 | 低 |
| `ui.settings.conversion` | 文件、教务和同步入口 | 教务入口改为固定郑大，移除学校选择分支 | 中 |
| `ui.schoolselection.web` | WebView 登录、JS bridge、导入生命周期 | 保留 WebView，增加郑大专用导入按钮/脚本能力 | 高 |
| `ui.schoolselection.list` | 多校目录与适配器选择 | 从用户流程移除；旧代码可暂留以降低编译风险 | 中 |
| `assets/offline_repo` | 多校适配器和索引 | 新增单一郑大脚本，用户入口不再读取多校目录 | 中 |
| `data.repository.CourseConversionRepository` | 导入 JSON 落库 | 复用现有契约，补充去重/异常边界验证 | 中 |
| `res/values/strings.xml` | UI 文案 | 更新品牌和郑大导入文案 | 低 |

## S.U.P.E.R 基线

- Single Purpose：学校选择、WebView 和业务导入耦合；本次将用户入口收敛为固定郑大。
- Unidirectional Flow：现有 JS → AndroidBridge → Repository 链路可复用。
- Ports over Implementation：`AndroidBridge` 已是 JS 与领域层边界，新增脚本不直接接触数据库。
- Environment-Agnostic：郑大 URL、frame 路径和节次规则需集中在专用脚本/常量。
- Replaceable Parts：保留导入 JSON 契约，使未来更换郑大页面解析器不影响课表 UI。
