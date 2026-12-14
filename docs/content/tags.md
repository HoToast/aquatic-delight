# 标签字典

[内容总览](README.md) · [配方](recipes.md) · [作物](crops.md) · [鱼篓分区](equipment.md#basket)

本页按**标签 ID**统计本模组直接写入的成员。同一 ID 的多个文件合并显示。其他模组或数据包还能扩充公共标签。`#` 表示引用另一个标签，「可选」表示对应物品缺失时可跳过。配方表里的 `#raw_fish_meat` 等短名都以 `aquatic_delight:` 为命名空间。

每端由本模组直接写入 25 个物品标签。Forge 初审表还列入外部牛奶标签，因此该表有 26 行记录。

## 本模组物品标签

最后一列只列直接引用该标签的配方产物。「—」表示没有直接作为原料引用，仍可能被其他标签嵌套或供外部数据包使用。

<!-- content:tags -->
| 物品标签 | 直接成员或嵌套标签 | 配方直接产物 |
| --- | --- | --- |
| `#aquatic_delight:cooked_fish_balls` | `aquatic_delight:cooked_fish_ball` | — |
| `#aquatic_delight:cooked_fish_pastes` | `aquatic_delight:cooked_fish_paste` | — |
| `#aquatic_delight:fish_and_chips_ingredients` | `farmersdelight:cod_slice`、`aquatic_delight:sea_bream_slice`、`aquatic_delight:grouper_slice`、`aquatic_delight:toothfish_slice`、`aquatic_delight:shark_slice`、`aquatic_delight:parrotfish_slice`、`aquatic_delight:anglerfish_slice`、`aquatic_delight:sailfish_slice` | 炸鱼薯条 |
| `#aquatic_delight:fish_skewer_ingredients` | `aquatic_expansion:raw_mackerel`、`minecraft:cod`、`minecraft:salmon`、`aquatic_expansion:raw_marine_angelfish`、`aquatic_expansion:raw_parrotfish` | 生鱼串 |
| `#aquatic_delight:ingredients` | `aquatic_delight:scallion`、`aquatic_delight:chopped_scallions`、`aquatic_delight:wasabi`、`aquatic_delight:wasabi_paste` | — |
| `#aquatic_delight:meat_mallets` | `aquatic_delight:meat_mallet` | 肉槌工具条件 |
| `#aquatic_delight:raw_crab_meat` | `aquatic_delight:crab_meat`、`aquatic_expansion:raw_king_crab_leg` | 蟹肉炒饭 |
| `#aquatic_delight:raw_fish_balls` | `aquatic_delight:fish_ball` | — |
| `#aquatic_delight:raw_fish_cuts` | `aquatic_delight:hairtail_cut`、`aquatic_delight:barracuda_cut` | 生鱼糜 |
| `#aquatic_delight:raw_fish_meat` | `#aquatic_delight:raw_fish_slices`、`#aquatic_delight:raw_fish_cuts`、`minecraft:cod`、`minecraft:salmon`、`aquatic_expansion:raw_anglerfish`、`aquatic_expansion:raw_barracuda`、`aquatic_expansion:raw_catfish`、`aquatic_expansion:raw_grouper`、`aquatic_expansion:raw_grouper_fillet`、`aquatic_expansion:raw_hairtail`、`aquatic_expansion:raw_mackerel`、`aquatic_expansion:raw_marine_angelfish`、`aquatic_expansion:raw_parrotfish`、`aquatic_expansion:raw_sea_bream`、`aquatic_expansion:raw_shark_steak`、`aquatic_expansion:raw_skipjack_tuna`、`aquatic_expansion:raw_sturgeon`、`aquatic_expansion:raw_tuna_steak`（可选）、`aquatic_expansion:sailfish_fillet`、`aquatic_expansion:toothfish_fillet` | 马赛鱼汤、海鲜炒饭 |
| `#aquatic_delight:raw_fish_pastes` | `aquatic_delight:fish_paste` | 生鱼丸 |
| `#aquatic_delight:raw_fish_slices` | `aquatic_delight:mackerel_slice`、`aquatic_delight:skipjack_tuna_slice`、`aquatic_delight:bluefin_tuna_slice`、`aquatic_delight:sailfish_slice`、`aquatic_delight:shark_slice`、`aquatic_delight:grouper_slice`、`aquatic_delight:sea_bream_slice`、`aquatic_delight:parrotfish_slice`、`aquatic_delight:toothfish_slice`、`aquatic_delight:anglerfish_slice`、`farmersdelight:cod_slice`、`farmersdelight:salmon_slice` | 奶油海鲜浓汤、西班牙海鲜饭、海鲜意面、生鱼糜 |
| `#aquatic_delight:sandwich_vegetables` | `minecraft:carrot`、`farmersdelight:tomato`、`farmersdelight:onion`、`farmersdelight:cabbage`、`farmersdelight:cabbage_leaf`、`aquatic_delight:scallion`、`aquatic_delight:chopped_scallions` | 金枪鱼三明治 |
| `#aquatic_delight:scallion_ingredients` | `aquatic_delight:scallion`、`aquatic_delight:chopped_scallions` | 生梭鱼串、生乌贼串、生鱼串、生带鱼串、生鲷鱼串、生鲣鱼串 |
| `#aquatic_delight:skewers` | `minecraft:stick`、`minecraft:bamboo` | 生梭鱼串、生乌贼串、生鱼串、生带鱼串、生鲷鱼串、生鲣鱼串 |
<!-- /content -->

## 替换边界

- `#aquatic_delight:raw_fish_meat` 包含生鱼片和生鱼段两个子标签。修改任一子标签会影响马赛鱼汤和海鲜炒饭。主模组的生鲶鱼、生鲟鱼在通用生鱼肉标签里，默认鱼篓未收录它们。
- 普通生鱼串只看 `#aquatic_delight:fish_skewer_ingredients`。鱼丸串直接使用原版木棍。添加通用鱼肉成员不会自动扩大这两种配方的原料范围。
- 蟹肉炒饭接受生蟹肉或生雪蟹腿。蟹黄面直接指定生蟹肉。雪蟹腿的实际 ID 保留了 `king_crab_leg` 字样，详见[前置条件](compatibility.md)。
- 金枪鱼意面、金枪鱼土豆炖锅和葱拌金枪鱼接受两种生鱼片。金枪鱼沙拉与三明治使用对应熟鱼片。选择项写在具体配方内，没有独立金枪鱼分类。
- `#forge:milk` 属于 Forge 侧的外部输入标签，附属模组不向它写入成员。NeoForge 侧按配方使用奶桶或奶瓶。小葱不写入洋葱专用标签，山葵也不替代其他香料。

## 向外部物品标签追加的成员

<!-- content:other_tags -->
| 范围 | 物品标签 | 本模组写入 |
| --- | --- | --- |
| 两端 | `#curios:back` | `aquatic_delight:fish_basket` |
| 两端 | `#farmersdelight:tools/knives` | `aquatic_delight:sea_platinum_knife` |
| 两端 | `#farmersdelight:wild_crops` | `aquatic_delight:wild_scallions`、`aquatic_delight:wild_wasabi` |
| 两端 | `#minecraft:villager_plantable_seeds` | `aquatic_delight:scallion`、`aquatic_delight:wasabi` |
| Forge | `#forge:crops` | `#forge:crops/scallion`、`#forge:crops/wasabi` |
| Forge | `#forge:crops/scallion` | `aquatic_delight:scallion` |
| Forge | `#forge:crops/wasabi` | `aquatic_delight:wasabi` |
| Forge | `#forge:tools/knives` | `aquatic_delight:sea_platinum_knife` |
| Forge | `#forge:vegetables` | `#forge:vegetables/scallion` |
| Forge | `#forge:vegetables/scallion` | `aquatic_delight:scallion` |
| NeoForge | `#c:crops` | `#c:crops/scallion`、`#c:crops/wasabi` |
| NeoForge | `#c:crops/scallion` | `aquatic_delight:scallion` |
| NeoForge | `#c:crops/wasabi` | `aquatic_delight:wasabi` |
| NeoForge | `#c:foods/vegetable` | `#c:foods/vegetable/scallion` |
| NeoForge | `#c:foods/vegetable/scallion` | `aquatic_delight:scallion` |
| NeoForge | `#c:tools/knife` | `aquatic_delight:sea_platinum_knife` |
<!-- /content -->

## 方块标签

<!-- content:block_tags -->
| 方块标签 | 本模组写入 |
| --- | --- |
| `#aquatic_delight:wild_scallions_soil` | `#minecraft:dirt` |
| `#aquatic_delight:wild_wasabi_soil` | `minecraft:grass_block`、`minecraft:dirt`、`minecraft:moss_block`、`minecraft:clay` |
| `#farmersdelight:wild_crops` | `aquatic_delight:wild_scallions`、`aquatic_delight:wild_wasabi` |
| `#minecraft:crops` | `aquatic_delight:scallions`、`aquatic_delight:wasabi` |
<!-- /content -->

## 生物群系标签

<!-- content:biomes -->
| 群系标签 | 包含群系 |
| --- | --- |
| `#aquatic_delight:wild_scallions_high` | `minecraft:plains`、`minecraft:sunflower_plains`、`minecraft:meadow` |
| `#aquatic_delight:wild_scallions_low` | `minecraft:taiga`、`minecraft:river` |
| `#aquatic_delight:wild_scallions_medium` | `minecraft:forest`、`minecraft:birch_forest`、`minecraft:flower_forest`、`minecraft:cherry_grove` |
| `#aquatic_delight:wild_wasabi_caves` | `minecraft:lush_caves` |
| `#aquatic_delight:wild_wasabi_high` | `minecraft:cherry_grove` |
| `#aquatic_delight:wild_wasabi_low` | `minecraft:birch_forest`、`minecraft:forest`、`minecraft:river` |
| `#aquatic_delight:wild_wasabi_medium` | `minecraft:meadow`、`minecraft:taiga`、`minecraft:old_growth_pine_taiga`、`minecraft:old_growth_spruce_taiga` |
<!-- /content -->

[Forge 标签源目录](../../src/main/resources/data/aquatic_delight/tags) · [Forge 雪蟹附加包](../../src/main/resources/snow_crab/data/aquatic_delight/tags/items/raw_crab_meat.json) · [NeoForge 标签源目录](../../neoforge-1.21.1/src/main/resources/data/aquatic_delight/tags)
