# RPG-HUD · M3E Purple

一个把 Minecraft HUD 重绘为 **Material 3 Expressive 紫色风格**的客户端模组。

> 本项目是 [Raelzaryn/RPG-Hud](https://github.com/Raelzaryn/RPG-Hud)（原作者 KurodaAkira）的二次开发版本，
> 基于上游 `MC-Fabric-26.2` 分支。按 **GPL-3.0** 许可发布，详见 [LICENSE](LICENSE)。

## 下载

**[⬇ 前往 Releases 下载最新版本](https://github.com/JINCAI395/RPG-Hud-M3E/releases/latest)**

| 文件 | 说明 |
|---|---|
| [`26.2.Fabric.RPG-HUD.by.Jasenon-3.13.jar`](https://github.com/JINCAI395/RPG-Hud-M3E/releases/download/v3.13/26.2.Fabric.RPG-HUD.by.Jasenon-3.13.jar) | 模组本体，装这个 |
| [`26.2.Fabric.RPG-HUD.by.Jasenon-3.13-sources.jar`](https://github.com/JINCAI395/RPG-Hud-M3E/releases/download/v3.13/26.2.Fabric.RPG-HUD.by.Jasenon-3.13-sources.jar) | 源码包，IDE 调试用，一般不需要 |

### 安装步骤

1. 装 [Fabric Loader](https://fabricmc.net/) 0.19.3+
2. 装 [Fabric API](https://modrinth.com/mod/fabric-api) 0.152.2+26.2
3. 把 jar 丢进 `.minecraft/mods/`
4. 需要 Java 25+

纯客户端模组，服务端不用装。ModMenu 可选，装了能在游戏内改配置。

## 与上游的区别

上游提供 7 套 HUD 样式（Vanilla / Simplified / Default / Extended / Full Texture / Hotbar / Modern）。
本项目**移除了全部原有样式**，改为手写的一套 M3E 紫色样式：

- **悬浮物品栏**：`primary-container` 胶囊底板 + 柔和投影 + 高光描边，离屏幕底边悬浮 10px，选中格为圆形高亮
- **条形元素**：血量 / 饥饿 / 护甲 / 氧气 / 经验 / 等级 / 坐骑血量 / 跳跃条全部重绘为紫色胶囊，
  堆叠沿用上游 Simple 样式的几何（一行三段 + 下方横贯经验条）
- **卡片与 chip**：头像卡、时钟、FPS、系统时间、物品详情、罗盘、状态效果、实体检查均改为 M3 圆角容器
- **纯代码绘制**：不再依赖 `interface.png` 贴图

## 支持版本

| 项 | 值 |
|---|---|
| Minecraft | 26.2 |
| 加载器 | Fabric Loader 0.19.3+ |
| 依赖 | Fabric API 0.152.2+26.2（ModMenu 可选，用于游戏内配置界面） |
| Java | 25+ |
| 侧 | 纯客户端，服务端无需安装 |

## 构建

```bash
JAVA_HOME=/path/to/jdk25 ./gradlew build
```

产物位于 `build/libs/`。

## 许可

本项目继承上游的 **GNU General Public License v3.0**。

- 允许使用、修改、二次分发
- 分发修改版时必须同样以 GPL-3.0 开源并提供完整源码
- 必须保留原作者版权声明

上游早期版本（1.17 / 1.19.3 等分支）曾以 CC0-1.0 发布，新版本已改标 GPL-3.0。
