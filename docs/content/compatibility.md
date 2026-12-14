# 版本与兼容性

[内容总览](README.md) · [安装说明](../../README_cn.md) · [NeoForge 构建说明](../../neoforge-1.21.1/README.md)

两个工程的模组 ID 均为 `aquatic_delight`。客户端和服务端应选择与 Minecraft、加载器对应的同一套模组。以下是当前工程的构建版本与加载条件。

<!-- content:versions -->
| 组件 | Forge工程 | NeoForge工程 |
| --- | --- | --- |
| Minecraft | 1.20.1 | 1.21.1 |
| 构建加载器 | 47.4.29 | 21.1.267 |
| 允许加载器 | `[47.1.0,48)` | `[21.1.267,21.2)` |
| Java | 17 | 21 |
| 主模组构建版本 | 2.2.2 | 2.2.2 |
| 主模组准入范围 | `[2.2.2,2.2.2-dev),(2.2.2-dev,)` | `[2.2.2,2.2.2-dev),(2.2.2-dev,)` |
| Farmer’s Delight | `[1.20.1-1.3.4]` | `[1.3.4]` |
| Curios 可选 | `[5.14.1+1.20.1,6)` | `[9.6.1+1.21.1,10)` |
<!-- /content -->

## 安装边界

- **Aquatic Expansion** 和 **Farmer’s Delight** 都是强制前置。最低主模组正式版为 2.2.2，旧版与已知的 2.2.2-dev 不支持。两端已验证的是正式版 2.2.2。更高版本满足版本范围后仍需核对接口、物品 ID 和数据包。
- **Curios** 为可选前置。缺失时鱼篓仍可手持、放置和存储，背饰穿戴、背部渲染、穿戴快捷键与自动收集不可用。安装后使用标准 `back` 槽，其他模组和整合包可以调整可用槽数。
- **JEI** 为可选配方查询工具。Forge 验证组合使用 JEI 15.75.0.239 和 mezz_config 0.7.1，NeoForge 使用 JEI 19.32.0.359。砧板、烹饪锅复用农夫乐事类别。鲣鱼干单刀消耗方式另见物品提示。
- **存档**　两个版本的鱼篓存储格式不同。没有验证直接跨加载器迁移存档。更换版本前应备份存档并核对[鱼篓存货](equipment.md#basket)。

## 更新主模组时优先检查

| 变更 | 直接关联点 | 建议核对范围 |
| --- | --- | --- |
| 新增鱼种 | [食材标签](tags.md)、[鱼篓分类](equipment.md#basket)、[配方](recipes.md) | 判断是否应纳入通用料理、专属加工或鱼篓。新增物品不会自动获得专属配方 |
| 改名或移除物品 | [外部物品对照](recipes.md)、物品标签与雪蟹条件 | 核对旧 ID、存档迁移、失效配方和替代原料，显示名改动与注册 ID 改动分开处理 |
| 重构 Java 注册类 | `aquaticexpansion.registry.ModItems` 的 `RAW_OYSTER`、`CUTTLEBONE`，Forge 还引用 `RAW_KING_CRAB_LEG` | 检查鱼篓生牡蛎例外、雪蟹腿准入和乌贼骨概率副产物 |
| 重构海铂金材质 | `aquaticexpansion.item.SeaPlatinumTier.INSTANCE`、`sea_platinum_ingot` | 核对厨刀注册、耐久、附魔及修复材料 |
| 改变食物属性或容器能力 | 鱼篓合法性检查、配方收益和餐具 | 核对受影响的专属格、食用结果和返还物 |
| 改动前置砧板或烹饪锅 | 砧板注入点、工具条件、配方格式与隐式盛装容器 | 核对鲣鱼干第 32 刀、整组概率副产物、锅内盛装和相应 JEI 展示 |

## 两端差异

| 内容 | Forge | NeoForge |
| --- | --- | --- |
| 配方、掉落、物品标签目录 | `recipes`、`loot_tables`、`tags/items` | `recipe`、`loot_table`、`tags/item` |
| 厨刀工具条件 | `farmersdelight:tool_action`、`#forge:tools/knives` | `farmersdelight:item_ability`、`#c:tools/knife` |
| 牛奶选项 | `#forge:milk` | `neoforge:compound` 枚举奶桶与奶瓶 |
| 生雪蟹腿进入生蟹肉标签 | 由内置资源包按注册表条件追加 | 基于主模组 2.2.2 直接写入标签 |
| 堆肥 | 公共初始化注册 | `neoforge/data_maps/item/compostables.json` |
| 鱼篓存货 | 自定义 NBT | 原版容器组件 |

### Forge 条件配方

<!-- content:conditions -->
| Forge配方 | 生效条件 |
| --- | --- |
| [`cooking/seared_bluefin_tuna_steak`](../../src/main/resources/data/aquatic_delight/recipes/cooking/seared_bluefin_tuna_steak.json) | 存在 `aquatic_expansion:raw_tuna_steak` |
| [`cooking/ultimate_umami_fried_rice`](../../src/main/resources/data/aquatic_delight/recipes/cooking/ultimate_umami_fried_rice.json) | 存在 `aquatic_expansion:raw_king_crab_leg` 且 缺少 `aquatic_expansion:raw_king_crab_body` |
| [`crab_leg_sushi_roll`](../../src/main/resources/data/aquatic_delight/recipes/crab_leg_sushi_roll.json) | 存在 `aquatic_expansion:cooked_king_crab_leg` 且 缺少 `aquatic_expansion:raw_king_crab_body` |
| [`cutting/cooked_tuna_steak`](../../src/main/resources/data/aquatic_delight/recipes/cutting/cooked_tuna_steak.json) | 存在 `aquatic_expansion:cooked_tuna_steak` |
| [`cutting/mallet/raw_tuna_steak`](../../src/main/resources/data/aquatic_delight/recipes/cutting/mallet/raw_tuna_steak.json) | 存在 `aquatic_expansion:raw_tuna_steak` |
| [`cutting/raw_tuna_steak`](../../src/main/resources/data/aquatic_delight/recipes/cutting/raw_tuna_steak.json) | 存在 `aquatic_expansion:raw_tuna_steak` |
<!-- /content -->

雪蟹兼容检查沿用重制前的 ID。主模组保留了 `raw_king_crab_leg`，移除了 `raw_king_crab_body`。Forge 的[标签补充逻辑](../../src/main/java/aquaticdelight/recipe/SnowCrabCompat.java)也检查这两个条件。NeoForge 直接引用目标正式版的食材。

## 维护入口

- Forge 使用 [gradle.properties](../../gradle.properties)、[build.gradle](../../build.gradle) 和 [mods.toml](../../src/main/resources/META-INF/mods.toml)。
- NeoForge 使用 [gradle.properties](../../neoforge-1.21.1/gradle.properties)、[build.gradle](../../neoforge-1.21.1/build.gradle) 和 [neoforge.mods.toml](../../neoforge-1.21.1/src/main/resources/META-INF/neoforge.mods.toml)。
- 农夫乐事升级时先检查 [Forge 切割注入](../../src/main/java/aquaticdelight/mixin/CuttingBoardMixin.java)、[Forge 副产物](../../src/main/java/aquaticdelight/recipe/FixedChanceResult.java)与 [NeoForge 切割注入](../../neoforge-1.21.1/src/main/java/aquaticdelight/mixin/CuttingBoardMixin.java)。改变依赖声明不能代替兼容验证。
