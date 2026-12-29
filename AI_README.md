# EZNuclear

EZNuclear是一个Minecraft模组，专门用于管理和控制IndustrialCraft 2 (IC2) 和Draconic Evolution (DE) 中的核反应堆爆炸行为。该模组允许服务器管理员更好地控制核反应堆的爆炸机制，防止意外或恶意的破坏，并提供延迟和手动触发选项。

## 功能特性

### 1. 爆炸拦截与管理
- **IC2核反应堆爆炸控制**：拦截IC2核反应堆的爆炸，并提供配置选项来控制是否允许爆炸发生
- **Draconic Evolution反应堆爆炸控制**：拦截DE反应堆的爆炸，并提供配置选项来控制是否允许爆炸发生
- **爆炸延迟机制**：在爆炸发生前提供可配置的延迟时间，让玩家有时间撤离或做准备

### 2. 手动触发系统
- **命令触发**：提供"坏了坏了"命令，允许玩家手动触发已延迟的爆炸
- **全局触发**：提供"核电，轻而易举啊！"命令，触发所有已计划的爆炸
- **精确控制**：支持对特定位置的爆炸进行手动触发，而不影响其他区域

### 3. 防重复处理机制
- **位置跟踪**：跟踪已处理的爆炸位置，防止同一位置的爆炸被重复处理
- **时间窗口**：实现10秒的时间窗口机制，防止连锁反应导致的重复拦截
- **去重逻辑**：确保手动触发执行后，相同位置的爆炸不会被重复拦截
- **实例级幂等**：`TileEntityNuclearReactorMixin` 在 `TileEntityNuclearReactorElectric#explode` 上记录「本实例已熔毁过」：第二次及以后的调用在 HEAD 取消，首次熔毁返回时把 `heat` 归零。用于阻止同一坐标残留的旧反应堆实例每隔约 2 秒重复熔毁
- **位置级登记**：`PendingMeltdown.DETONATED_POSITIONS` 记录 `(x, y, z, 维度)` 已引爆的位置，`IC2ExplosionMixin` 取消同坐标的重复核爆（不播报、不排程）；该坐标重新出现一台尚未熔毁的反应堆时，由它在 `explode` 入口调用 `PendingMeltdown.releaseDetonatedFor` 解除登记。两项状态都只在内存中

### 4. 配置选项
- **IC2爆炸控制**：`IC2Explosion` - 启用/禁用IC2核反应堆爆炸
- **DE爆炸控制**：`DEExplosion` - 启用/禁用Draconic Evolution反应堆爆炸
- **手动触发需求**：`requireCommandToExplode` - 要求玩家使用命令手动触发爆炸
- **触发权限**：`TriggerRequireOP` - 默认 true，开启时只有 OP 才能用触发指令引爆；关闭时任何人都能触发（单人/局域网房主始终允许）
- **延迟时间**：`explosionDelaySeconds` - 配置爆炸前的延迟时间（秒）
- **IC2 威力覆写**：`IC2ManualExplosiveOverride` / `IC2ManualExplosivePower` - IC2 侧开关与威力（1~60，默认读取 IC2 配置的 `protection/nukeExplosionPowerLimit`，读不到则 20）
- **DE 威力覆写**：`DEManualExplosiveOverride` / `DEManualExplosivePower` - DE 侧开关与威力（1~50），默认关闭即沿用 DE 燃料威力
- **威力倍数**：`explosionMultiplier` - 本模组触发的 IC2 核爆按 IC2 自算威力乘以该值，默认 10.0（范围 1~100）
- **威力上限**：`explosionPowerCap` - 倍数计算后的上限，默认 200.0，0 表示不设上限

### 5. 消息通知系统
- **预警告**：在爆炸前发送"核电，轻而易举啊！"消息通知玩家
- **交互提示**：发送"坏了坏了"消息提示玩家可以手动触发
- **拦截通知**：当爆炸被成功拦截时显示"[EZNuclear]成功拦截了一个爆炸"

### 6. 十倍核爆

- **点位**：IC2 自己算出的威力取自 `ExplosionIC2` 的 `explosionSize`（反应堆熔毁按元件累计，核弹按装药量，均受 `config/IC2.ini` 的 `protection/nukeExplosionPowerLimit` 约束）
- **放大**：`Config.applyMultiplier(double nativePower)` 先乘以 `explosionMultiplier`，再按 `explosionPowerCap` 截断；`nativePower <= 0` 时原样返回，避免把无效威力放大成有效爆炸
- **执行**：`ExplosionIC2` 的 `explosionSize` 是 final 字段，无法就地改写，因此延时结束后用 `PendingMeltdown.createAndExecuteIC2ExplosionAt` 在同坐标新建一个 `ExplosionIC2` 实例执行
- **实测对照**（同一坐标、同一份区域存档，原生威力 5）：倍数 1 移除 31 个方块、水平最远 4 格、垂直最深 3 格；倍数 10 移除 57128 个方块、水平最远 60 格、垂直最深 45 格
- **开销**：`ExplosionIC2` 的射线数约 `2 * steps^2`，而 `steps` 与 `power / 0.4` 成正比，故开销约按威力平方增长。默认上限取 200 是刻意选择：满载超能硅岩四联燃料棒的反应堆 IC2 自算威力为 442，200 处截断后单次停顿约十秒，既让熔毁具有摧毁性又不会拖垮服务器；实测见下一行
- **停顿实测**（6G 堆、默认地形）：威力 100 约 0.9 秒、200 约 10.7 秒、300 约 11.6 秒、400 约 60.4 秒、500 约 98.6 秒、600 约 56.7 秒、700 约 156.2 秒；停顿受地形与射线随机分布影响，非严格单调
- **硬上限**：`spigot.yml` 的 `timeout-time` 默认为 300 秒，威力 800 与 1000 均在此时间内跑不完，看门狗打印 `Startup script './start.sh' does not exist! Stopping server.` 后直接终止服务端（不是卡死，是进程退出）。在线环境建议上限 200~300
- **告警**：实际威力达到 `Config.STALL_WARN_POWER`（300）时，`IC2ExplosionMixin` 在延时前额外输出一条 warn 日志，提示主线程停顿风险。默认上限 200 造成的约十秒停顿属预期惩罚效果，故阈值取 300 而非 200

### 7. 自动扫描功能
- **过热检测**：定期扫描世界中的反应堆，检测温度超过2000度的过热反应堆
- **自动处理**：对检测到的过热反应堆安排延迟爆炸或发送警告消息

### 7. 客户端可选安装

- **结论**：本模组没有任何客户端内容（无渲染、无 GUI、无按键绑定、无自定义网络包），服务端安装即可生效，客户端装与不装都能进服
- **注解**：`EZNuclear.java` 的 `@Mod` 声明 `acceptableRemoteVersions = "*"`，`NetworkModHolder` 对 `"*"` 选 `IgnoredChecker`（`check` 恒真），握手阶段不再比对本模组版本
- **握手版本**：`@Mod` 刻意不写 `version`，FML 的 `FMLModContainer` 只有在注解为空时才去 jar 根目录读 `version.properties` 的 `<modid>.version`；握手报文用这个 internalVersion，而显示版本仍取 `mcmod.info`、随 git tag 递增
- **为何固定成 1.1.1**：早期发布的 1.1.1 客户端没有 `acceptableRemoteVersions`，本机构造的是 `DefaultNetworkChecker`，要求服务端上报版本与本地版本精确相等（`NetworkModHolder.acceptVersion`）；固定成 1.1.1 才能让这批客户端继续进服。实测：服务端 `EZNuclear@1.1.1`、两端 `Rejecting connection` 计数均为 0、登录成功
- **边界**：固定值只对 1.1.1 有效。玩家若持有 1.2.0 / 1.3.0 的 jar，需要推送升级或临时修改 `version.properties`

## 依赖项

此模组需要以下前置模组：
- IndustrialCraft 2 (IC2)
- structurelib
- dreamcraft
- gregtech
- Draconic Evolution

## 使用说明

### 基本使用
1. 安装模组及其依赖项
2. 启动服务器，模组会自动创建配置文件
3. 根据需要调整配置文件中的参数
4. 重启服务器以应用配置更改

### 调试命令

- `/eznuclear nuke <x> <y> <z> [power]` - 在指定坐标人为制造一次 IC2 核爆（权限等级 2）。该爆炸与反应堆熔毁同源，同样经过拦截、倍数与延时流程，用于验证配置；`power` 省略时为 5.0，控制台执行时作用于维度 0
- `/eznuclear reactor <x> <y> <z>` - 在指定坐标即时搭建满载反应堆并熔毁：放下 `Ic2Items.nuclearReactor`（meta 5）与六面 `reactorChamber` 使容积达 9×6=54 格，逐格放入 `ItemList.RodNaquadria4`，`setHeat(getMaxHeat())` 后调用 `calculateHeatEffects()` 交由 IC2 自己判定。威力由 IC2 计算（每根四联棒 8，合计 442），用于验证上限与停顿；这是真实爆炸，必须在可丢弃区块执行

### 手动触发爆炸
- 当`requireCommandToExplode`设置为true时，需要玩家在聊天中输入"坏了坏了"来手动触发已计划的爆炸
- 输入"核电，轻而易举啊！"可以触发所有已计划的爆炸
- `TriggerRequireOP`为true时（默认），只有 OP 可以使用这两个指令；设为 false 则任何人都能触发。单人游戏与局域网房主始终允许

### 配置调整
编辑配置文件以调整以下参数：
- 是否启用IC2/DE爆炸
- 爆炸延迟时间
- 是否需要手动触发
- 爆炸威力倍数与上限（`explosionMultiplier` / `explosionPowerCap`）
- 需要固定威力时的覆写开关与数值

## 技术实现

该模组使用Mixin技术注入到IC2和DE的核心类中，通过拦截关键方法来控制爆炸行为。主要的注入点包括：
- `ic2.core.ExplosionIC2#doExplosion` - 控制IC2爆炸
- `ic2.core.block.reactor.tileentity.TileEntityNuclearReactorElectric#explode` - 同一实例只熔毁一次（`TileEntityNuclearReactorMixin`），并在新反应堆开始熔毁时解除同坐标的位置级登记
- `com.brandon3055.draconicevolution.common.tileentities.multiblocktiles.reactor.TileReactorCore#goBoom` - 控制DE反应堆爆炸

所有状态（延时任务、手动引信、放行令牌、去重标记）都由 `com.czqwq.EZNuclear.data.PendingMeltdown` 统一管理，
以 `(x, y, z, 维度)` 为 key，任务在服务器 tick 线程中执行。

## 适用版本

- Minecraft 1.7.10
- 需要Forge模组加载器

## 注意事项

- IC2核反应堆在爆炸被阻止后仍会被移除：IC2 在调用爆炸前就已经清空了反应堆并移除了核心与腔体方块
- 默认按十倍放大：IC2 侧的原生威力（反应堆熔毁按元件累计，核弹按装药量）乘以 `explosionMultiplier`（默认 10.0），再被 `explosionPowerCap`（默认 200.0）截断；DE 侧不受倍数影响，仍按燃料计算（约 2~20）
- 需要固定威力时打开对应侧开关并用 `IC2ManualExplosivePower` / `DEManualExplosivePower` 指定威力（1~50），此时 IC2 侧不参与倍数计算
- 威力上限默认 200：本模组的定位是惩罚手段，满载反应堆熔毁应当具有摧毁性；IC2 的破坏半径与威力成正比、波及体积约按三次方增长，继续调高前先读上面的停顿实测
- 上限不是内存问题而是看门狗问题：实测 6G 堆下威力 1000 也能完成，但耗时超过 `spigot.yml` 的 `timeout-time`（300 秒）会被 Spigot 直接终止服务端；实用上限 200~300
- 旧的 `IC2ExplosionPower` / `DEExplosionPower` 已被上面的配置取代，老配置文件里的这两项不再生效
- 触发指令默认需要 OP 权限，避免任意玩家引爆全服已排队的爆炸