# 依赖图

```mermaid
flowchart TD
  T1[固定郑大入口] --> T3[WebView 导入生命周期]
  T2[郑大 iframe 解析脚本] --> T3
  T4[品牌与文案] --> T6[构建与交付]
  T3 --> T6
  T5[移除多校用户流程] --> T6
```
