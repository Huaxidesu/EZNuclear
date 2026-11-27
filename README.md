为GTNH设计的"核电轻而易举模组"

* 负责实现拦截爆炸(可配置)时发送轻而易举!
* 支持龙堆/IC反应堆拦截
* 本模组触发的 IC2 核爆按原版威力的 **10 倍** 生效（可配置，并受威力上限约束）

|  GTNH 版本  | 起始兼容版本  | 最新兼容版本 |                                                            下载                                                            | 维护状态 |
|:---------:|:-------:|:------------:|:--------------------------------------------------------------------------------------------------------------------------:| :--: |
|   2.9+    |  1.0.8  |    1.2.0     |   [![1.7.0](https://img.shields.io/badge/release-v1.2.0-00FF00)](https://github.com/Huaxidesu/EZNuclear/releases/tag/1.2.0)    |  ✔️  |
|   2.8+    |  1.0.0  | 1.1.0-2.8.x  | [![1.6.5](https://img.shields.io/badge/release-1.1.0-0000FF)](https://github.com/czqwq/EZNuclear/releases/tag/1.1.0-2.8.x) |  ❌️  |

## 十倍核爆

IC2 自己算出的核爆威力（反应堆熔毁按元件累计，核弹按装药量，二者都受 `config/IC2.ini` 的
`protection/nukeExplosionPowerLimit` 约束）会被本模组按 `explosionMultiplier` 放大，再按
`explosionPowerCap` 截断：

| 配置项 | 默认值 | 说明 |
|---|---|---|
| `explosionMultiplier` | 10.0 | 威力倍数，范围 1~100 |
| `explosionPowerCap` | 100.0 | 放大后的威力上限，0 表示不设上限 |

默认值下，装一颗铀块的核弹原生威力为 5，实际爆炸威力为 50；满装核弹或大型反应堆熔毁会在
100 处被截断。上限取 100 而非更高，是因为 IC2 的破坏半径与威力成正比、波及体积约按三次方增长：
威力翻十倍，方块数量约提高三个数量级，单次爆炸会长时间占用主线程。确有需要时自行调高该上限。

同一区域、同一坐标的对照实测（原生威力 5）：

| 倍数 | 移除方块数 | 水平最远 | 垂直最深 |
|---|---|---|---|
| 1（原版） | 31 | 4 格 | 3 格 |
| 10（本模组默认） | 57128 | 60 格 | 45 格 |

## 调试命令

```
/eznuclear nuke <x> <y> <z> [power]
```

在指定坐标制造一次 IC2 核爆，需要权限等级 2（OP）。该爆炸与反应堆熔毁同源，因此同样会经过
拦截、倍数与延时流程，用于验证配置是否生效；`power` 省略时为 5，即一颗铀块核弹的原生威力。
控制台执行时作用于主世界（维度 0）。

## 配置

首次启动后生成 `config/EZNuclear.cfg`，修改后需重启服务器：

| 配置项 | 默认值 | 说明 |
|---|---|---|
| `IC2Explosion` | true | 是否允许 IC2 反应堆的核爆发生，关闭时直接阻止并播报 |
| `DEExplosion` | true | 是否允许 Draconic Evolution 反应堆爆炸 |
| `requireCommandToExplode` | false | 为 true 时爆炸只登记不执行，需玩家用指令引爆 |
| `TriggerRequireOP` | true | 触发指令是否要求 OP |
| `explosionDelaySeconds` | 5 | 爆炸前的延迟秒数 |
| `IC2ManualExplosiveOverride` / `IC2ManualExplosivePower` | false / 60 | 是否改用固定威力覆盖 IC2 侧（1~60） |
| `DEManualExplosiveOverride` / `DEManualExplosivePower` | false / 20 | 是否改用固定威力覆盖 DE 侧（1~50） |
| `explosionMultiplier` | 10.0 | 核爆威力倍数 |
| `explosionPowerCap` | 100.0 | 放大后的威力上限，0 表示不限制 |
| `taskTimeoutMinutes` | 10 | 定时任务的清理超时（分钟） |

手动触发指令为聊天内容「坏了坏了」（引爆已登记的手动引信）与「核电，轻而易举啊！」（立即执行全部已登记任务）。
