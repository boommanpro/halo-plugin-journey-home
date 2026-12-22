# 开发指南

Journey Home 插件的技术实现、数据接口与升级说明。构建与本地预览命令见 [README](../README.md#开发)。

## 技术实现

```
halo-plugin-journey-home/
├── src/main/java/run/halo/journeyhome/
│   ├── endpoint/      # 公开 API（/journey-api/street）+ Console API（config / categories）
│   ├── extension/     # JourneyPageConfig 配置模型
│   ├── service/       # StreetService（博客内容聚合）/ JourneyConfigService
│   └── dto/           # StreetVo / PageConfigVo / CategoryVo
├── src/main/resources/
│   ├── static/                          # 3D 前端产物（street.js / street.css / three.js）
│   └── extensions/                      # ReverseProxy 静态资源声明 + 匿名访问权限
├── frontend/          # 3D 小街源码（Vite + Three.js，内嵌模式构建）
└── ui/                # Console 管理端（Vue 3 + @halo-dev/console-shared）

halo-theme-boommanpro/
└── templates/journey.html   # 页面模板：主题布局框架 + 3D 容器 + 引用插件静态资源
```

- **页面渲染**：`/journey` 由 Halo 页面机制 + 主题 `journey` 模板渲染（主题布局、CSS 变量、暗色模式原生适配）；模板内容区放置 `#journey-street` 容器并引用 `/plugins/JourneyHome/assets/street.js|css`
- **3D 资源**：前端构建产物（固定文件名）随插件 JAR 分发，经 `ReverseProxy` 在 `/plugins/JourneyHome/assets/**` 匿名访问
- **数据接口**（仅 GET、匿名可访问）：

| 接口 | 说明 |
|---|---|
| `GET /journey-api/street` | 街道数据（主建筑 / 分类地标 / 文章建筑 / 统计） |

- **建筑变体**：屋顶（坡顶 / 单坡 / 平顶）、墙色、高度、宽度按建筑索引确定性轮换，同数据渲染稳定

## 从 0.1.x 升级（不兼容变更）

1. **先升级主题到 ≥ 1.3.0**（新版 `journey` 模板），再升级本插件到 0.2.0
2. `/journey-3d/` 独立页面已移除
3. **站点管理（JourneyStation 手动维护）已删除**，街道数据全部来自博客文章与分类；旧站点数据保留在数据库但不再使用
4. Console 中 journey 页面确认模板为 **journey**；导航菜单无需改动
