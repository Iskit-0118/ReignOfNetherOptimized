# Reign of Nether Optimized

[Reign of Nether](https://modrinth.com/mod/reign-of-nether-rts) 的性能优化 mod。通过 Mixin 替换了原 mod 里几处开销较大的查找和同步逻辑。

## 环境

- Minecraft 1.20.1
- Forge 47.x
- Reign of Nether 1.5.2（只支持这一个版本）

## 安装

把 `ronoptimized-0.1.3.jar` 和 Reign of Nether 一起放进 `mods/`。联机时服务端和客户端都要装。

## 优化内容

- 单位 ID 索引（客户端）：原 mod 每收到一个单位同步包，都要遍历所有单位找对应的 ID，现在改成哈希表查找。
- 建筑区块索引（客户端和服务端）：`findBuilding`、`isPosInsideAnyBuilding`、`isPosInsideFarm` 原来每次都遍历所有建筑，现在只检查所在区块里的建筑。
- 单位同步去重（服务端）：原 mod 每秒把所有单位的状态重发给所有玩家，现在只发有变化的部分，每 5 秒做一次完整同步。网络包格式没有改动。

## 构建

需要 JDK 17，Gradle 由 wrapper 自动下载。先把 Reign of Nether 1.5.2 的 jar 放到 `libs/reignofnether-1.5.2.jar`，然后运行：

```bash
./gradlew build
```

生成的 jar 在 `build/libs/` 下。

## 当前状态

- Releases 里的 0.1.3 不是用 Gradle 构建的，而是手动编译后按 SRG 映射表重映射的，还没有在真实的 Forge 环境里加载过。
- 还没有做联机测试和性能测试。

## 许可证

GPL-3.0-only。

基于 Reign of Nether 1.5.2（提交 [`25c5082`](https://github.com/SoLegendary/reignofnether/commit/25c5082ed3d242224ec8e9330bd99695be1d179b)）开发，原 mod 作者是 [SoLegendary](https://github.com/SoLegendary/reignofnether)。本仓库不包含原 mod 的代码。
