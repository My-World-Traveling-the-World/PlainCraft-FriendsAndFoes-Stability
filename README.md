<div align="center">

# PlainCraft Friends&Foes Stability

**Friends&Foes 铜傀儡缺失关键帧动画防崩补丁（Minecraft >=1.21 · Fabric）**

![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-%3E%3D1.21%20(1.21.1)-62B47A?style=flat-square)
![Fabric Loader](https://img.shields.io/badge/Loader-Fabric-DBD0B4?style=flat-square)
![Environment Both](https://img.shields.io/badge/Environment-Client%20%26%20Server-5B9BD5?style=flat-square)
![Java 21+](https://img.shields.io/badge/Java-21%2B-ED8B00?style=flat-square)
![License MIT](https://img.shields.io/badge/License-MIT-blue?style=flat-square)
[![GitHub Stars](https://img.shields.io/github/stars/My-World-Traveling-the-World/PlainCraft-FriendsAndFoes-Stability?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-FriendsAndFoes-Stability/stargazers)
[![GitHub Issues](https://img.shields.io/github/issues/My-World-Traveling-the-World/PlainCraft-FriendsAndFoes-Stability?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-FriendsAndFoes-Stability/issues)

</div>

## 解决的问题

防止 **Friends&Foes** 的铜傀儡（`CopperGolemEntity`）在尝试启动某个未注册或缺失的关键帧动画时抛出 `RuntimeException("Keyframe animation '...' is not added.")`，从而避免服务端 tick 中断或客户端/服务端崩溃。

## 目标模组与运行端

| 项 | 值 |
| --- | --- |
| 模组 ID | `plaincraft-friendsandfoes-stability` |
| 当前版本 | `0.1.0-local` |
| 目标上游模组 | `friendsandfoes`（`*`，基于 `4.0.26+mc1.21.1` 验证） |
| 运行端（`environment`） | `*`（客户端与服务端双端通用） |
| 许可证 | `MIT`（见 `fabric.mod.json`） |

## 实现机制

通过 Mixin（`CopperGolemAnimationMixin`，`@Mixin(value = CopperGolemEntity.class, remap = false)`，`plaincraft-friendsandfoes-stability.mixins.json` 中 `required: false`）实现：

1. 使用 `@Redirect(method = "tryToStartAnimation(...)", require = 0)` 拦截 `CopperGolemEntity.isKeyframeAnimationRunning(AnimationHolder)` 调用。
2. 若内部抛出 `RuntimeException` 且异常消息匹配 `"Keyframe animation '...' is not added."`，则捕获并返回 `true`，使 `tryToStartAnimation` 跳过本次缺失动画的启动流程；其他异常按原逻辑继续抛出。

> [!NOTE]
> 本工程由已部署 JAR 反编译恢复而来，采用 `net.fabricmc:intermediary:1.21.1:v2` 映射与 `-proc:none` 编译，详情见 [RECOVERY.md](RECOVERY.md)。

```mermaid
flowchart LR
    A["CopperGolemEntity.tryToStartAnimation"] --> B["CopperGolemAnimationMixin 拦截 isKeyframeAnimationRunning"]
    B -->|"正常返回"| C["按原逻辑决定是否启动动画"]
    B -->|"抛出 Keyframe animation '...' is not added."| D["捕获并返回 true（跳过缺失动画）"]
    B -->|"其他 RuntimeException"| E["原样抛出"]
```

## 依赖关系

- **运行时依赖**（`fabric.mod.json`）：
  - `fabricloader`: `>=0.16.0`
  - `minecraft`: `>=1.21`
  - `friendsandfoes`: `*`
- **构建期依赖**（`build.gradle`）：
  - 需通过 `-PfriendsAndFoesJar` 传入上游 `friendsandfoes-fabric-*.jar`（`compileOnly`），使 `CopperGolemEntity` 与 `AnimationHolder` 在编译期可见。

## 构建方式

环境要求：JDK 21、Gradle Wrapper（9.4.1）。当上游在整合包停用时，在独立目录提供对应上游 JAR 作为编译输入即可：

```powershell
.\gradlew.bat build -PfriendsAndFoesJar=<Friends & Foes Fabric 4.0.26 JAR 路径>
```

构建产物输出至 `build/libs/`。

## 整合包当前状态

- **上游现状**：上游 `Friends&Foes` 在整合包中当前可能处于停用状态；本稳定性补丁工程与构建管线保持可用，在重新启用上游模组或提供对应编译输入时可直接构建与部署。
---

## 🧩 云游四海生态

本项目属于 **[云游四海（PlainCraft）](https://github.com/My-World-Traveling-the-World)** Minecraft 1.21.1 Fabric 开源模组生态：

- 🌏 **[云游四海组织主页](https://github.com/My-World-Traveling-the-World)** — 全生态 44 个公开模组/组件索引与世界生成架构总览
- 🔌 **[PlainCraft-Worldgen-API](https://github.com/My-World-Traveling-the-World/PlainCraft-Worldgen-API)** — 公共世界生成与负载协同前置契约（`roadweaver_api`）
- 🌊 **[Streams-Reflowing](https://github.com/My-World-Traveling-the-World/Streams-Reflowing)** → 🏯 **[PlainCraft-Great-Wall](https://github.com/My-World-Traveling-the-World/PlainCraft-Great-Wall)** → 🛤️ **[Roadweaver-Remastered](https://github.com/My-World-Traveling-the-World/Roadweaver-Remastered)** — 主世界严格串行生成核心三部曲
