# Halo Journey Home · 旅程主页

把 `/journey` 变成一条可漫步的 **3D 纸墨小街** 的 [Halo](https://halo.run) 插件。建筑由博客内容实时生成：走进每栋房子，读一篇文章、逛一个分类、认识博主。写作即存档，构建即思考。

- **演示站**：<https://boommanpro.cn/>（小街见 [/journey](https://boommanpro.cn/journey)）
- **主主题**：[halo-theme-boommanpro](https://github.com/boommanpro/halo-theme-boommanpro)（`>= 1.3.0`，提供 `journey` 页面模板）
- **环境要求**：Halo `>= 2.20`，JDK 21，Node 20+，pnpm 9

## 特性

- **内嵌主题页面**：保留主题的页头、导航与页脚，3D 小街嵌在内容区
- **建筑即博客内容**：主建筑是「关于我」，分类建筑显示该分类最新 5 篇文章，文章建筑弹出摘要并可跳转原文
- **完整 3D 交互**：拖动环顾、滚轮缩放、点击空地自动寻路、方向键 / WASD 行走、日夜切换、全屏
- **Console 可视化配置**：主建筑信息、作为地标的分类、文章建筑数量

## 安装

1. 从 [Releases](https://github.com/boommanpro/halo-plugin-journey-home/releases) 下载最新的 `halo-plugin-journey-home-x.y.z.jar`
2. Halo Console → **插件** → **安装** → 上传 JAR，启动插件
3. 确认存在 slug 为 `journey` 的页面，且模板为 **journey**（没有的话：Console → 页面 → 新建，slug 填 `journey`，模板选 **journey**，发布）

## 使用

在 Console → **插件** → **旅程主页** → **页面设置** 中配置：

- **主建筑**：标题、招牌副标题、卡片简介、「查看完整介绍」跳转链接（默认 `/about`）
- **分类建筑**：勾选作为地标的分类（按勾选顺序，最多 4 个；不勾选时自动取文章数前 2）
- **街道规模**：文章建筑数量（4–12，默认 6）

页面标题与副文案在 Console 的「页面」中编辑。街道数据全部来自已发布的文章与分类，无需手动维护。

## 操作

| 操作 | 功能 |
|---|---|
| 拖动 / 滚轮 | 旋转环顾 / 缩放街区 |
| 点击空地 | 小人自动步行过去 |
| `←→↑↓` / `W` `A` `S` `D` | 手动行走 |
| 点击建筑 | 打开对应卡片 |
| 右侧工具条 | 日夜切换 / 全景 / 全屏 / 帮助 |

## 开发

```bash
# 构建全部（前端 3D + Console UI + 后端，产出 JAR）
./gradlew build

# 本地预览 3D 小街（带 mock 数据的宿主页）
cd frontend && pnpm install && pnpm dev
# 打开 http://127.0.0.1:5173/embed-demo.html
```

技术实现、数据接口与从 0.1.x 升级的说明见 [开发指南](docs/development.md)。

## 许可

[MIT](https://opensource.org/licenses/MIT)

## 参考

- <https://ibrothergang.com/>
