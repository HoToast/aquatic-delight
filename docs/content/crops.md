# 作物、野生植株与堆肥

[内容总览](README.md) · [食材](ingredients.md) · [群系与土壤标签](tags.md) · [砧板](recipes.md#cutting)

## 种植与采收

| 作物 | 种植物品 ID | 栽培方块 ID | 野生方块及其物品 ID | 厨刀加工 |
| --- | --- | --- | --- | --- |
| 小葱 | `scallion` | `scallions` | `wild_scallions` | 葱花 ×2 |
| 山葵 | `wasabi` | `wasabi` | `wild_wasabi` | 芥末 ×2 |

两种作物直接用收获的食材种植，无独立种子。沿用原版作物的生长、湿润耕地加成及骨粉催熟机制，也可种在农夫乐事富饶耕地上。种植山葵不检查水源、群系或遮阴。

| 生长年龄 | 模型阶段 | 不带时运的破坏掉落 |
| --- | --- | --- |
| 0、1 | stage0 | 该作物 ×1 |
| 2、3 | stage1 | 该作物 ×1 |
| 4、5 | stage2 | 该作物 ×1 |
| 6 | stage3 | 该作物 ×1 |
| 7 | stage3 | 该作物 ×2–4 |

**年龄 6 和 7 外观相同，只有 7 成熟。** 成熟掉落在基础数量上使用时运二项加成，每级多一次判定，成功概率约 57.14%。参见[小葱方块状态](../../src/main/resources/assets/aquatic_delight/blockstates/scallions.json)、[山葵方块状态](../../src/main/resources/assets/aquatic_delight/blockstates/wasabi.json)和[作物掉落表](../../src/main/resources/data/aquatic_delight/loot_tables/blocks)。

## 自然生成

配置名链接至植株、数量和基底参数。概率链接至放置参数。每个区块按概率尝试一簇，实际株数可低于目标。半径单位为格，水源半径为「—」时没有临水条件。

<!-- content:worldgen -->
| 配置名 | 群系 | 每区块尝试 | 目标株数 | 半径 | 水源半径 | 定位 |
| --- | --- | --- | --- | --- | --- | --- |
| [`wild_scallions_high`](../../src/main/resources/data/aquatic_delight/worldgen/configured_feature/wild_scallions_high.json) | 平原、向日葵平原、草甸 | [1/12](../../src/main/resources/data/aquatic_delight/worldgen/placed_feature/wild_scallions_high.json) | 3–8 | 4 | — | 地表 |
| [`wild_scallions_low`](../../src/main/resources/data/aquatic_delight/worldgen/configured_feature/wild_scallions_low.json) | 针叶林、河流 | [1/48](../../src/main/resources/data/aquatic_delight/worldgen/placed_feature/wild_scallions_low.json) | 3–8 | 4 | — | 地表 |
| [`wild_scallions_medium`](../../src/main/resources/data/aquatic_delight/worldgen/configured_feature/wild_scallions_medium.json) | 森林、白桦森林、繁花森林、樱花树林 | [1/24](../../src/main/resources/data/aquatic_delight/worldgen/placed_feature/wild_scallions_medium.json) | 3–8 | 4 | — | 地表 |
| [`wild_wasabi_caves`](../../src/main/resources/data/aquatic_delight/worldgen/configured_feature/wild_wasabi_caves.json) | 繁茂洞穴 | [1/16](../../src/main/resources/data/aquatic_delight/worldgen/placed_feature/wild_wasabi_caves.json) | 2–5 | 3 | 2 | 地下 |
| [`wild_wasabi_high`](../../src/main/resources/data/aquatic_delight/worldgen/configured_feature/wild_wasabi_high.json) | 樱花树林 | [1/8](../../src/main/resources/data/aquatic_delight/worldgen/placed_feature/wild_wasabi_high.json) | 2–5 | 3 | 2 | 地表 |
| [`wild_wasabi_low`](../../src/main/resources/data/aquatic_delight/worldgen/configured_feature/wild_wasabi_low.json) | 白桦森林、森林、河流 | [1/32](../../src/main/resources/data/aquatic_delight/worldgen/placed_feature/wild_wasabi_low.json) | 2–5 | 3 | 2 | 地表 |
| [`wild_wasabi_medium`](../../src/main/resources/data/aquatic_delight/worldgen/configured_feature/wild_wasabi_medium.json) | 草甸、针叶林、原始松木针叶林、原始云杉针叶林 | [1/16](../../src/main/resources/data/aquatic_delight/worldgen/placed_feature/wild_wasabi_medium.json) | 2–5 | 3 | 2 | 地表 |
<!-- /content -->

- 小葱要求下方属于 `#minecraft:dirt` 且植株可存活。山葵只在草方块、泥土、苔藓块或黏土上自然生成。
- 每株独立检查空位、基底、群系和存活条件。山葵以基底为中心，检查水平圆形半径内、同高度及上下各一层的水源方块。两者均不替换已有植被，也不在水下生成。
- 繁茂洞穴配置从地表下方逐列向下寻找合法空位。第一株确定洞穴地面后，其余植株在该高度上下两格内寻找位置。
- 破坏野生植株通常获得一份对应食材。剪刀获得植株本身，可重新放置。野生山葵的水源条件只用于自然生成，装饰放置和骨粉繁殖不要求临水。
- 野生植株没有生长年龄。骨粉有 80% 概率进入繁殖尝试。周围 9 × 3 × 9 区域同类已达 10 株时停止，否则在附近尝试繁殖，最多新增一株。

## 堆肥

<!-- content:compost -->
| 物品 | 注册ID | 成功率 |
| --- | --- | --- |
| 小葱 | `aquatic_delight:scallion` | 65% |
| 葱花 | `aquatic_delight:chopped_scallions` | 30% |
| 山葵 | `aquatic_delight:wasabi` | 65% |
| 芥末 | `aquatic_delight:wasabi_paste` | 30% |
| 野生小葱 | `aquatic_delight:wild_scallions` | 65% |
| 野生山葵 | `aquatic_delight:wild_wasabi` | 65% |
<!-- /content -->

上表记录游戏使用的基础堆肥概率。Forge 使用[公共初始化](../../src/main/java/aquaticdelight/AquaticDelight.java)，NeoForge 使用[堆肥数据表](../../neoforge-1.21.1/src/main/resources/data/neoforge/data_maps/item/compostables.json)。

[植株生成代码](../../src/main/java/aquaticdelight/worldgen/WildCropPatch.java) · [野生植物行为](../../src/main/java/aquaticdelight/crop/WildIngredientBlock.java) · [Forge 群系修改器](../../src/main/resources/data/aquatic_delight/forge/biome_modifier) · [NeoForge 群系修改器](../../neoforge-1.21.1/src/main/resources/data/aquatic_delight/neoforge/biome_modifier)
