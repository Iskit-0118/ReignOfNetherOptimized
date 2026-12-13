# Reign of Nether Optimized 0.1.3

仅针对 Minecraft Forge 1.20.1 / Reign of Nether **1.5.2**。
源码基准：[25c5082ed3d242224ec8e9330bd99695be1d179b](https://github.com/SoLegendary/reignofnether/commit/25c5082ed3d242224ec8e9330bd99695be1d179b)；原项目版本字段为 1.5.2，构建使用 Forge 47.4.0 / Java 17。

## 构建

1. 安装 JDK 17 和 Gradle 8.8（Gradle 需要联网取得 Forge/Minecraft 依赖）。
2. 将原版正式发行文件放到 `libs/reignofnether-1.5.2.jar`。
3. 在本目录执行 `gradle build`。ForgeGradle 对本地依赖进行反混淆，并在 `jar` 后执行 `reobfJar`。
4. 构建成功后使用 `build/libs/ronoptimized-0.1.3.jar`。将它与原 Mod 一起放入 `mods/`；多人游戏建议服务端及各客户端都安装。

0.1.3 测试 JAR 由 javac --release 17 针对从上游源码核对的 API 签名编译，再依据 Minecraft 1.20.1 官方名称与 SRG 对照表手动重映射字节码。模拟 API 仅供编译和测试，不包含在最终 JAR 内。构建环境无 Gradle、Forge 和原版发行 JAR，外网依赖下载失败，因此未进行完整 ForgeGradle 构建、实际 Mixin 注入或实机测试。该 JAR 为试用版，不保证能够在实际环境加载。

## 三项补丁

### 1. 单位 ID 索引（客户端）

- `UnitIndex`：FastUtil `Int2ObjectOpenHashMap`，在原列表 `add`、`removeIf`、`clear` 时维护索引；原列表及其遍历顺序保持不变。
- `UnitClientIndexMixin`：拦截原有单位状态/工人/资源/驻守/动画等按 ID 查找的循环；空闲工人 ID 同步改为直接索引。
- `VirtualUnitIndexMixin`：小地图虚拟单位位置同步亦使用相同索引，不改变虚拟单位状态与原处理逻辑。

### 2. 建筑空间索引（客户端和服务端）

- `BuildingIndex`：按 16×16 区块的 X/Z 坐标维护建筑候选集合；原列表结构变化后按需重建。建筑原点在边界外也纳入索引；重叠建筑遵循原列表顺序。
- `BuildingServerIndexMixin` / `BuildingClientIndexMixin`：在各自的静态初始化结束时安装索引列表。
- `BuildingUtilsMixin`：只替换 `findBuilding`、`isPosInsideAnyBuilding`、`isPosInsideFarm` 的候选列表，保留原有精确判定。未改写 `isPosPartOfAnyBuilding`（其实际方块映射可能随结构升级扩展到初始边界之外），也没有更改建筑建造/拆除逻辑。

### 3. 单位网络增量同步（服务端）

- `PeriodicSyncMixin`：只替换 `UnitServerEvents.onWorldTick` 中原来的周期同步调用，保持原有 20 tick 周期和包格式。
- `DeltaSync`：逐玩家、逐实体、逐字段比较已发送状态；资源、坐标/生命、驻守、老兵标记、闲置工人状态及完整物品 NBT 仅在变化时更新。活动工人仍按原频率同步（客户端有采集倒计时及目标农田依赖）。原广播在所有玩家均需更新时仍广播，否则定向发送。
- `UnitSyncMixin`、`WorkerSyncMixin`、`InventorySyncMixin`：原有事件驱动的显式同步照常执行，只使对应周期缓存失效。首次同步、实体重新追踪、解除追踪、重连、玩家维度变更、实体移除、对局重置和服务器停止均按生命周期清理相关缓存。每5轮周期同步清除一次快照（正常 TPS 下约5秒），保留权威状态纠正，避免客户端自身更新导致长期失同步。
- 视野规则沿用原 Mod：统计包使用 `getOnPos()`，工人及物品包使用 `blockPosition()`；资源/驻守/老兵沿用原广播语义。没有新增网络协议。
- 原来的空闲工人 ID 列表包及建筑同步包不去重；前者会触发基于本地所有权的重新计算，而本项目已优化其客户端 ID 查询。

## 验证范围

已通过模拟 API 下的 Java 17 编译、单位加入/替换/删除/清空、建筑负坐标/跨区块/原点越界/重叠顺序/增删、首次同步/重复去重/资源变化/玩家重新追踪/显式同步缓存失效/迷雾可见性恢复/物品 NBT 变化/对局重置测试。

0.1.3 加入用户提供的原始图标，复核 Mixin 注解保留策略及 1.20.1 SRG 映射。模拟 API 下的原名和 SRG 字节码逻辑测试均通过。未进行真实 Forge 构建、游戏内 Mixin 注入、联机回归、性能基准测试；没有实测 FPS/TPS 提升数值。仅有这三个优化模块，无配置界面、额外游戏内容、迷雾改写或寻路改写。

原项目：SoLegendary/reignofnether；本工程依赖原项目且不包含原 Mod 的 JAR，采用 GPL-3.0-only。参考原项目的 `UnitClientEvents`、`MinimapClientEvents`、`BuildingUtils`、`BuildingPlacement`、`BuildingClientEvents`、`BuildingServerEvents`、`UnitServerEvents` 及相关单位同步包实现。
